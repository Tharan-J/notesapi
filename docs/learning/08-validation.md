# 08 - Request Validation

Request Validation ensures that incoming data payloads conform to expected format, type, and size constraints before processing.

---

## 1. What problem existed?
Before automated validation frameworks, developers had to write repetitive nested `if-else` blocks in their code to check if strings were null, lists were empty, or numbers fell in range.

## 2. Why was this concept invented?
Writing manual checks leads to massive boilerplate code, inconsistencies, and bugs. JSR-380 (Java Bean Validation) was invented to standardize declarative metadata validation. By decorating fields with annotations (like `@NotNull`, `@Size`), developers define validation rules directly on the data structures, letting frameworks intercept invalid payloads automatically.

## 3. Traditional implementation before this concept existed
In Stage 1, we validated inputs manually inside the controller:
```java
if (title == null || title.trim().isEmpty()) {
    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title is required");
}
```

## 4. Problems with the traditional implementation
* **Boilerplate**: Validation code cluttered business flow and controller logic.
* **Inconsistency**: Different developers wrote different checks, returning inconsistent error messages.
* **No Standard Response**: Creating nested loops to report multiple validation errors was complex and custom-built.

## 5. Modern Spring Boot implementation
Spring Boot uses the Hibernate Validator engine. By declaring `@Valid` on controller methods, Spring intercepts requests and validates `@NotBlank` and `@Size` fields on the DTO:
```java
public class NoteRequest {
    @NotBlank(message = "Title is required")
    @Size(max = 100, message = "Title must not exceed 100 characters")
    private String title;
}
```
In Controller:
```java
@PostMapping
public ResponseEntity<NoteResponse> createNote(@Valid @RequestBody NoteRequest request) { ... }
```

## 6. How this project changed after introducing it
In Stage 6, we added `spring-boot-starter-validation` to `pom.xml`, decorated `NoteRequest` fields, and refactored the controller. We also created `FavoriteRequest` to prevent the PATCH endpoint from failing validation since it only expects the `favorite` field.

## 7. Responsibilities of Validation
* **Filter Malformed Payload**: Ensuring request bodies conform to structural bounds.
* **Return Feedback**: Informing clients exactly *which* fields failed constraints.
* **Protect Systems**: Preventing corrupt/oversized inputs from entering databases.

## 8. Responsibilities Validation should NEVER have
* **Business Authorization**: Validation checks data syntax, not *who* is allowed to change it.
* **Data Persistence**: Validation should not query databases to check complex rules.

## 9. Real industry examples
* Registration forms enforcing passwords meet strength rules.
* Restricting payment amount inputs to positive decimals.

## 10. Common beginner mistakes
* **Forgetting `@Valid`**: Declaring validation constraints on DTO classes but forgetting to add the `@Valid` or `@Validated` annotation on the controller parameter. Spring will silently bypass validation!
* **Overlapping PATCH Validation**: Reusing a DTO with strict `@NotBlank` annotations on partial updates (PATCH) where fields are missing. Solve this using dedicated DTOs (like our `FavoriteRequest`).

## 11. Interview questions
1. **How does Spring trigger bean validation?**
   * *Answer*: When a controller method parameter is annotated with `@Valid`, Spring's `MethodValidationInterceptor` intercepts the call, invokes the JSR-380 Validator engine to scan annotations, and throws `MethodArgumentNotValidException` if violations are found.
2. **What is the difference between `@NotNull`, `@NotEmpty`, and `@NotBlank`?**
   * *Answer*: `@NotNull` checks if the reference is not null. `@NotEmpty` checks if the string length or collection size is greater than 0. `@NotBlank` checks if the string is not null and contains at least one non-whitespace character.

## 12. Things to inspect inside this repository
* `NoteRequest.java` and `FavoriteRequest.java` under the `dto` package: Observe the validation annotations.
* `NoteController.java`: Observe the `@Valid` declarations.

## 13. Suggested experiments
* Start the application and try to post an empty note:
  ```bash
  curl -X POST -H "Content-Type: application/json" -d '{"title": "", "content": ""}' http://localhost:8080/notes
  ```
  Inspect the HTTP status code (400 Bad Request) and the JSON error response details.

## 14. Next concept to study
[09 - Global Exception Handling](09-exception-handling.md)
