# 05 - Service Layer

The Service Layer coordinates business logic, encapsulates use cases, and acts as a barrier between web controllers and data access components.

---

## 1. What problem existed?
When business requirements grow, controllers quickly expand. If validation, calculations, pagination calculations, database transaction control, and routing are all written in the controller, it becomes a massive "God Object."

## 2. Why was this concept invented?
The Service layer was introduced to enforce the **Separation of Concerns** principle. It isolates business algorithms, workflow orchestrations, and transactions so they can be reused across different controllers, message queues, or CLI interfaces.

## 3. Traditional implementation before this concept existed
In Stage 1 and Stage 2, all business decisions (pagination slicing, favorite filters, creation default flags, updating timestamp clocks) were coded inside the HTTP handler methods of `NoteController.java`.

## 4. Problems with the traditional implementation
* **Zero Code Reuse**: If we wanted to create a CLI command or a cron job to create notes, we would have to copy-paste the creation logic from `NoteController`.
* **Testing Complexity**: To unit test business rules (e.g. pagination calculations), you had to mock HTTP contexts, route request variables, and instantiate complete web servers.
* **Violation of SRP**: The controller was forced to change both if the API URL changed *and* if the note creation rules changed.

## 5. Modern Spring Boot implementation
We write services as standard classes annotated with `@Service` (which registers them as beans in Spring's Application Context):
```java
@Service
public class NoteService {
    
    private final NoteRepository noteRepository;
    
    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }
    // Business logic methods
}
```

## 6. How this project changed after introducing it
In Stage 3, we extracted all business rules from `NoteController` into `NoteService.java`. The controller was left with the single responsibility of routing HTTP requests and return codes.

## 7. Responsibilities of a Service Layer
* **Enforce Business Invariants**: Validating operations (like enforcing page limits).
* **DTO Mapping**: Translating presentation-layer DTOs into core domain models.
* **Orchestration**: Directing the workflow (e.g., fetch from repository -> update fields -> save back -> map to DTO).

## 8. Responsibilities a Service Layer should NEVER have
* **HTTP/REST details**: The service must never handle `HttpServletRequest`, `HttpStatus` codes, or HTTP headers.
* **Low-Level Persistence**: It should not write direct memory storage queries or SQL statements (this belongs in the repository).

## 9. Real industry examples
* A `PaymentService` coordinating charging a customer card via Stripe, updating transaction logs, and emailing invoices.
* A `UserService` registering a profile and hashing user passwords.

## 10. Common beginner mistakes
* **Leaking HTTP concerns**: Passing `ResponseEntity` or request headers down into the service layer. This couples the service to the web layer, preventing reuse in cron jobs or background processors.
* **Creating redundant interfaces**: Creating a `NoteServiceInterface` and a `NoteServiceImpl` when there is only one implementation. This is unnecessary abstraction (over-engineering) unless you expect multiple implementations (like mock/real integrations).

## 11. Interview questions
1. **Why do we separate Controller logic from Service logic?**
   * *Answer*: To isolate presentation concerns (routing, parameters, serialization) from core business concerns. This improves code reusability, testability, and supports the Single Responsibility Principle.
2. **What should a Service layer do when a resource is not found?**
   * *Answer*: It should throw a custom business exception (e.g. `NoteNotFoundException`). It should NOT return HTTP-specific structures or nulls.

## 12. Things to inspect inside this repository
* `NoteService.java` under the `service` package: Look at the pagination boundaries and how it orchestrates DTO translation.

## 13. Suggested experiments
* Look at the constructor of `NoteService`. Try calling a service method from a mock test without starting Spring. Notice how easy it is to test because it does not depend on HTTP servlets.

## 14. Next concept to study
[06 - Repository Layer](06-repository.md)
