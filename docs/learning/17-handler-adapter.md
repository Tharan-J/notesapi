# 17 - HandlerAdapter

HandlerAdapter is an interface in Spring MVC that abstracts the execution of the selected request handler, handling argument resolution and method invocation details.

---

## 1. What problem existed?
Java methods have different signatures. One controller method might return a String (view name), another returns a custom DTO, one accepts a path variable and a query parameter, another accepts a JSON body. The `DispatcherServlet` cannot know how to map servlet request parameters to these diverse method parameters or execute them directly.

## 2. Why was this concept invented?
HandlerAdapter was invented to implement the **Adapter Design Pattern**. It isolates the `DispatcherServlet` from the specifics of how handlers are invoked. By utilizing adapters, the dispatcher calls a uniform method (`handle()`), and the adapter takes care of parsing parameters, resolving annotations, calling the target java method via reflection, and normalizing outputs.

## 3. Traditional implementation before this concept existed
Without an adapter, the main dispatcher servlet had to inspect class type signatures using extensive reflection blocks, hardcoding mappings for every possible parameter variation:
```java
// Conceptual dispatcher parsing code
if (method.getParameterTypes()[0] == Long.class) {
    Long p = Long.parseLong(request.getParameter("id"));
    method.invoke(controller, p);
}
```

## 4. Problems with the traditional implementation
* **Rigidity**: Adding new parameter bindings (like a custom headers annotation) required rewriting the core dispatcher.
* **Complexity**: Extremely complex reflection logic in the dispatcher, making it highly fragile.
* **Low Extensibility**: Developers could not support custom controller formats.

## 5. Modern Spring Boot implementation
Spring Boot registers `RequestMappingHandlerAdapter`. This class coordinates:
* **Argument Resolvers**: Dynamic parsers matching parameters (e.g. `@RequestBody`, `@PathVariable`, `@RequestParam`).
* **ReturnValue Handlers**: Resolving what to do with output data (e.g. `@ResponseBody` signals the adapter to pipe the return value directly through an HTTP converter).
```java
// RequestMappingHandlerAdapter reads:
// Method: NoteController.createNote(@RequestBody NoteRequest request)
// It selects: RequestResponseBodyMethodProcessor (to read JSON and write response)
```

## 6. How this project changed after introducing it
When you send a request to `PUT /notes/5` with a JSON body, the `RequestMappingHandlerAdapter`:
1. Extracts the variable `5` and maps it to the `Long id` parameter using a `PathVariableMethodArgumentResolver`.
2. Invokes Jackson to convert the body to `NoteRequest` using a `RequestResponseBodyMethodProcessor`.
3. Validates the object because `@Valid` is present.
4. Invokes the `updateNote` method in `NoteController` via reflection.

## 7. Responsibilities of HandlerAdapter
* **Resolve Arguments**: Parsing servlet parameters into typed method parameters.
* **Invoke Handler**: Executing the target controller method using reflection.
* **Process Output**: Converting return values into uniform response objects.

## 8. Responsibilities HandlerAdapter should NEVER have
* **Compute business logic**: It coordinates method signatures and parameters; it does not process notes operations.
* **Decide request paths**: Routing mapping belongs strictly to `HandlerMapping`.

## 9. Real industry examples
* Adapters mapping request parameters to Spring security credentials or oauth contexts.

## 10. Common beginner mistakes
* **Type mismatches**: Passing a non-numeric string (like `abc`) to a path variable mapped to a `Long` (e.g. `/notes/abc`). The adapter tries to convert `abc` to `Long`, failing with a `MethodArgumentTypeMismatchException` before the controller is run.
* **Forgetting `@RequestBody`**: Leaving out the `@RequestBody` annotation on an object parameter. The adapter will treat it as a query parameter (form-binding) and fail to parse the incoming JSON payload, resulting in empty properties.

## 11. Interview questions
1. **What is the role of `HandlerAdapter` in Spring MVC?**
   * *Answer*: It adapts the custom signatures of controller methods (inputs, returns, exceptions) to the standard interface required by the `DispatcherServlet`, executing parameter binding and invocation.
2. **What does `@RequestBody` do under the hood?**
   * *Answer*: It registers the parameter to be parsed by an argument resolver (specifically `RequestResponseBodyMethodProcessor`), which delegates to `HttpMessageConverters` to read the incoming HTTP request body stream and convert it into a Java object.

## 12. Things to inspect inside this repository
* `NoteController.java`: Observe the signature parameters. Note that some parameters use `@PathVariable`, some `@RequestParam`, and others `@RequestBody`.

## 13. Suggested experiments
* Send a GET request with a non-numeric ID:
  ```bash
  curl http://localhost:8080/notes/not-a-number
  ```
  Observe the type conversion failure thrown by the `HandlerAdapter` context, mapping to a `400 Bad Request` or general error.

## 14. Next concept to study
[18 - HttpMessageConverter](18-http-message-converter.md)
