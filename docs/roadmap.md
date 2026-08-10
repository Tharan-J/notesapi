# Backend Engineering Learning Roadmap

Welcome to the Notes API learning repository. This roadmap details the 9 stages of architectural evolution that this project has undergone. Each stage is designed to teach you not just *how* to build backend services in Spring Boot, but *why* modern software engineering practices evolved the way they did.

---

## The 9 Stages of Architectural Evolution

```mermaid
graph TD
    S1[Stage 1: Only Controller] --> S2[Stage 2: Model]
    S2 --> S3[Stage 3: Service]
    S3 --> S4[Stage 4: Repository]
    S4 --> S5[Stage 5: DTO]
    S5 --> S6[Stage 6: Validation]
    S6 --> S7[Stage 7: Global Exception Handling]
    S7 --> S8[Stage 8: Logging]
    S8 --> S9[Stage 9: Configuration & DI]
```

### Stage 1: Only Controller
* **Learning Focus**: HTTP routing, REST methods, and the basics of Spring MVC.
* **Implementation**: A single `NoteController` class containing all routing, request handling, business logic, and in-memory unstructured storage (`List<Map<String, Object>>`).
* **Why**: Understands the basic HTTP entry point and the immediate chaos of placing all concerns in one class (the monolithic controller).

### Stage 2: Model
* **Learning Focus**: Object-Oriented Design, type safety, and domain modeling.
* **Implementation**: Creation of the `Note.java` class under the `model` package. Refactored the controller to use `Note` objects instead of raw `Map` objects.
* **Why**: Teaches why type safety is critical to prevent runtime schema errors, and how to represent a resource as an object.

### Stage 3: Service
* **Learning Focus**: Separation of Concerns (SoC) and encapsulation of business logic.
* **Implementation**: Extracted business rules (filtering, pagination, timestamps, validations) into `NoteService.java`. The controller manually instantiates this service using `new NoteService()`.
* **Why**: Shows how to keep controllers light and focused on HTTP mapping while moving core domain logic to a reusable layer.

### Stage 4: Repository
* **Learning Focus**: Data access abstraction and decoupling business logic from persistence.
* **Implementation**: Created `NoteRepository.java` to manage the in-memory data store. The service now delegates data queries to the repository, instantiating it with `new NoteRepository()`.
* **Why**: Teaches how to prepare the application to switch storage mechanisms (e.g., from in-memory to PostgreSQL) without rewriting business logic.

### Stage 5: Data Transfer Objects (DTO)
* **Learning Focus**: Presentation layer isolation and security of system-managed fields.
* **Implementation**: Introduced `NoteRequest` and `NoteResponse` under the `dto` package. The service maps DTOs to/from domain models.
* **Why**: Explains why we must never expose our database schema (or internal model) directly to clients, preventing unauthorized updates to fields like `id` and `createdAt`.

### Stage 6: Validation
* **Learning Focus**: Declarative metadata constraints and Spring validation lifecycle.
* **Implementation**: Added JSR-380 validation annotations (`@NotBlank`, `@Size`) to `NoteRequest` and `@Valid` to the controller. Also introduced `FavoriteRequest` to prevent PATCH validation errors.
* **Why**: Demonstrates how to handle input validation declaratively before request payloads reach the business logic, keeping code clean.

### Stage 7: Global Exception Handling
* **Learning Focus**: Separation of error translation from business logic.
* **Implementation**: Created custom `NoteNotFoundException` and registered a `@RestControllerAdvice` (`GlobalExceptionHandler.java`) to format error responses into consistent JSON.
* **Why**: Explains why throwing raw HTTP status exceptions inside services is a code smell, and how a centralized exception translation layer keeps code clean and secure.

### Stage 8: Logging
* **Learning Focus**: Application telemetry, debugging, and production monitoring.
* **Implementation**: Replaced `System.out.println` or default stack traces with SLF4J logging statements across the Controller and Exception Handler.
* **Why**: Teaches how logging levels (DEBUG, INFO, WARN, ERROR) are used in real-world environments to monitor application health without cluttering files with stdout logs.

### Stage 9: Configuration & Dependency Injection
* **Learning Focus**: Inversion of Control (IoC), Spring Beans, and Bean lifecycle.
* **Implementation**: Annotated components with `@Service`, `@Repository`, and `@ConfigurationProperties`. Refactored from manual instantiation (`new`) to constructor-based dependency injection managed by Spring.
* **Why**: Teaches the core power of Spring—managing object lifetimes, wiring dependencies automatically, and enabling loose coupling for testing and extensibility.

---

## How to Study This Repository

1. **Follow the Git Log**: Checkout each commit sequentially to see the physical diffs of files as they evolved.
   ```bash
   git log --oneline --reverse
   ```
2. **Read the Docs**: Match each git commit with its respective document in `docs/learning/`.
3. **Run Experiments**: For every topic, complete the suggested experiments in the learning documents.
4. **Compare Files**: Compare the files in Stage 1 with Stage 9 to appreciate how a clean, scalable architectural pattern emerges from basic code.
