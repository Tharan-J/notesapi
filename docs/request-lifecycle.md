# Request Lifecycle

This document traces the complete lifecycle of an HTTP request as it flows through our Notes API application. We will use a `POST /notes` request containing the body `{"title": "Learn Spring", "content": "Study Request Lifecycle"}` as a concrete example to trace the journey from the client to the storage layer and back.

---

## Detailed Lifecycle Map

```mermaid
sequenceDiagram
    autonumber
    actor Client as Browser/Client
    participant Tomcat as Embedded Tomcat
    participant DS as DispatcherServlet
    participant HM as HandlerMapping
    participant HA as HandlerAdapter
    participant MC as HttpMessageConverter (Jackson)
    participant Ctrl as NoteController
    participant Svc as NoteService
    participant Repo as NoteRepository

    Client->>Tomcat: HTTP POST /notes (JSON payload)
    activate Tomcat
    Tomcat->>DS: HttpServletRequest wrapper object
    activate DS
    DS->>HM: Where should I send "POST /notes"?
    HM-->>DS: NoteController.createNote() Method Handler
    DS->>HA: Please execute this handler
    activate HA
    HA->>MC: Convert JSON body to NoteRequest object
    activate MC
    MC-->>HA: NoteRequest object
    deactivate MC
    HA->>HA: Run JSR-380 validation on NoteRequest
    HA->>Ctrl: invoke createNote(NoteRequest)
    activate Ctrl
    Ctrl->>Svc: createNote(NoteRequest)
    activate Svc
    Svc->>Repo: save(Note)
    activate Repo
    Repo-->>Svc: Saved Note entity
    deactivate Repo
    Svc-->>Ctrl: NoteResponse DTO
    deactivate Svc
    Ctrl-->>HA: ResponseEntity<NoteResponse>
    deactivate Ctrl
    HA-->>DS: ModelAndView (null for REST) / Response status
    deactivate HA
    DS->>MC: Convert NoteResponse object to JSON String
    activate MC
    MC-->>DS: JSON string payload
    deactivate MC
    DS-->>Tomcat: HttpServletResponse (JSON, Status: 201)
    deactivate DS
    Tomcat-->>Client: HTTP Response (Status: 201 Created)
    deactivate Tomcat
```

---

## Detailed Step-by-Step Breakdown

### 1. Browser/Client to HTTP Network
* **What Happens**: The user fills out a form or triggers a client-side fetch. The client opens a TCP connection to `http://localhost:8080` and sends a raw HTTP text payload.
* **Data Transferred**:
  ```http
  POST /notes HTTP/1.1
  Host: localhost:8080
  Content-Type: application/json
  Content-Length: 62

  {"title": "Learn Spring", "content": "Study Request Lifecycle"}
  ```

### 2. Embedded Tomcat Container
* **What Happens**: Spring Boot runs an embedded Apache Tomcat web server. Tomcat listens on port `8080`, accepts the TCP connection, parses the raw HTTP text, and wraps it into a standard Java Servlet engine object: `HttpServletRequest`.
* **Who Invokes Whom**: The operating system passes TCP socket packets to Tomcat's worker threads. Tomcat processes them and invokes the registered servlet's `service()` method.
* **Data Transferred**: `HttpServletRequest` containing headers, parameters, and an input stream for the body.

### 3. DispatcherServlet (The Front Controller)
* **What Happens**: The `DispatcherServlet` is the heart of Spring Web. It implements the *Front Controller Pattern*, routing all incoming requests through a single gateway to coordinate processing.
* **Who Invokes Whom**: Tomcat calls `DispatcherServlet.service(HttpServletRequest, HttpServletResponse)`.
* **Data Transferred**: `HttpServletRequest` and a blank `HttpServletResponse` context object.

### 4. HandlerMapping
* **What Happens**: The `DispatcherServlet` doesn't know which controller handles what. It asks `HandlerMapping` (specifically `RequestMappingHandlerMapping` which reads `@RequestMapping` and `@PostMapping` annotations) to locate the target method.
* **Who Invokes Whom**: `DispatcherServlet` calls `HandlerMapping.getHandler()`.
* **Data Transferred**: Returns a `HandlerExecutionChain` wrapping the controller method `NoteController.createNote(NoteRequest)`.

### 5. HandlerAdapter
* **What Happens**: The controller method can have any signature (different return types, arguments, etc.). Spring uses `HandlerAdapter` (specifically `RequestMappingHandlerAdapter`) to handle the dynamic invocation of the controller method.
* **Who Invokes Whom**: `DispatcherServlet` invokes `HandlerAdapter.handle()`.
* **Data Transferred**: Passes the request and the target controller method.

### 6. HttpMessageConverter & Jackson ObjectMapper (Request Deserialization)
* **What Happens**: The controller method expects a Java object (`NoteRequest`), but the request body contains a JSON string. The `HandlerAdapter` notices the `@RequestBody` annotation and calls `HttpMessageConverter` (specifically `MappingJackson2HttpMessageConverter`).
* **Who Invokes Whom**: `HandlerAdapter` invokes the converter. Under the hood, Jackson's `ObjectMapper` parses the JSON stream and instantiates a `NoteRequest` Java object.
* **Data Transferred**: JSON input stream is converted into a `NoteRequest` instance: `NoteRequest(title="Learn Spring", content="Study Request Lifecycle", favorite=null)`.

### 7. JSR-380 Validation Interceptor
* **What Happens**: The controller parameter is annotated with `@Valid`. Before invoking the controller method, the `HandlerAdapter` validates the fields of `NoteRequest` using Hibernate Validator (the JSR-380 implementation).
* **Who Invokes Whom**: `HandlerAdapter` calls the Validator. If validation fails (e.g. title is empty), it throws `MethodArgumentNotValidException`, aborting execution and routing the exception to our `GlobalExceptionHandler`.
* **Data Transferred**: The `NoteRequest` object.

### 8. Controller Execution
* **What Happens**: Having successfully resolved parameters and passed validation, the adapter invokes our controller.
* **Who Invokes Whom**: `HandlerAdapter` calls `NoteController.createNote(NoteRequest)`.
* **Data Transferred**: Passes `NoteRequest`. Returns `ResponseEntity<NoteResponse>`.

### 9. Service Layer Execution
* **What Happens**: The controller immediately delegates to the service layer. The service performs the business rules: mapping the request DTO to a domain entity, setting defaults (favorite status), and generating audit timestamps (`createdAt`, `updatedAt`).
* **Who Invokes Whom**: `NoteController` calls `NoteService.createNote(NoteRequest)`.
* **Data Transferred**: `NoteRequest` in, maps to `Note` domain entity inside the service.

### 10. Repository Layer (Data Access)
* **What Happens**: The service calls the repository to persist the record. The repository acts as a collection facade. In our app, it assigns a thread-safe ID via `AtomicLong` and adds the `Note` to the in-memory `CopyOnWriteArrayList`.
* **Who Invokes Whom**: `NoteService` calls `NoteRepository.save(Note)`.
* **Data Transferred**: `Note` entity is passed to repository, mutated with an ID, stored, and returned to the service.

### 11. Service to Controller Mapping (DTO Response)
* **What Happens**: The service receives the persisted `Note` entity. It maps the entity to a `NoteResponse` DTO to strip away any database-internal representation.
* **Who Invokes Whom**: `NoteRepository` returns the `Note` entity to `NoteService`. The service maps it and returns `NoteResponse` to `NoteController`.
* **Data Transferred**: `NoteResponse(id=1, title="Learn Spring", ...)` is returned to the controller.

### 12. Controller Response Wrap
* **What Happens**: The controller wraps the `NoteResponse` DTO in a `ResponseEntity` indicating the resource was created successfully.
* **Who Invokes Whom**: `NoteController` returns `ResponseEntity.status(HttpStatus.CREATED).body(NoteResponse)` back to the `HandlerAdapter`.
* **Data Transferred**: `ResponseEntity<NoteResponse>` with HTTP Status 201.

### 13. HttpMessageConverter (Response Serialization)
* **What Happens**: The controller returns a Java DTO. The client needs JSON text. The `DispatcherServlet` delegates back to `HttpMessageConverter` to serialize the response body.
* **Who Invokes Whom**: `DispatcherServlet` invokes `MappingJackson2HttpMessageConverter`. Jackson's `ObjectMapper` converts the `NoteResponse` object into a JSON string and writes it to the servlet's output stream.
* **Data Transferred**: Java `NoteResponse` object is written to the HTTP response stream as:
  ```json
  {"id":1,"title":"Learn Spring","content":"Study Request Lifecycle","favorite":false,"createdAt":"2026-08-10T11:30:00","updatedAt":"2026-08-10T11:30:00"}
  ```

### 14. Network Response to Client
* **What Happens**: Tomcat writes the headers and formatted response stream back to the socket connection, and the browser displays the JSON payload.
* **Data Transferred**:
  ```http
  HTTP/1.1 201 Created
  Content-Type: application/json
  Content-Length: 154

  {"id":1,"title":"Learn Spring","content":"Study Request Lifecycle","favorite":false,"createdAt":"2026-08-10T11:30:00","updatedAt":"2026-08-10T11:30:00"}
  ```
