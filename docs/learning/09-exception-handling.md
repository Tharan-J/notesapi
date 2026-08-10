# 09 - Global Exception Handling

Global Exception Handling intercepts runtime exceptions thrown by any layer of the application and formats consistent JSON error responses for the client.

---

## 1. What problem existed?
If an unhandled exception (like a null pointer, validation failure, or resource missing exception) occurs in a servlet, the servlet engine (Tomcat) returns a raw HTML stack trace page.

## 2. Why was this concept invented?
Raw stack traces are ugly, hard for API clients to parse, and a major security vulnerability (they leak directory structures, database schemas, and jar versions). A centralized Exception Translation mechanism was invented to catch any exception and format it into a standard JSON payload with a correct HTTP status code.

## 3. Traditional implementation before this concept existed
In Stage 6, we threw `ResponseStatusException` directly inside our services. While this returned correct HTTP statuses, it polluted business layers with HTTP dependencies, and made custom multi-field error formatting for validation failures impossible.

## 4. Problems with the traditional implementation
* **HTTP Pollution**: Service code had to import web libraries (`org.springframework.web.server.ResponseStatusException`).
* **Inflexible Payloads**: You could not easily customize the JSON shape returned for different exception types.
* **Leaking Infrastructure Details**: Generic exceptions still returned default container error layouts.

## 5. Modern Spring Boot implementation
We write custom business exceptions (like `NoteNotFoundException`) that extend `RuntimeException` (no HTTP details). We then use a controller advice bean annotated with `@RestControllerAdvice` and `@ExceptionHandler` to catch exceptions globally and map them to custom `ErrorResponse` payloads:
```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NoteNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NoteNotFoundException ex) {
        ErrorResponse error = new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
}
```

## 6. How this project changed after introducing it
In Stage 7, we created `NoteNotFoundException.java`, `ErrorResponse.java`, and `GlobalExceptionHandler.java`. We updated the service to throw `NoteNotFoundException`, removing all web library imports.

## 7. Responsibilities of Global Exception Handling
* **Intercept Failures**: Catching exceptions before they bubble up to the servlet container.
* **Translate to HTTP**: Mapping raw exceptions to correct HTTP status codes (400, 404, 500).
* **Format Errors**: Creating readable JSON responses (like mapping validation errors to specific field names).

## 8. Responsibilities Global Exception Handling should NEVER have
* **Recover Business State**: An exception handler formats errors; it should not attempt to retry or fix database state.
* **Handle Security/Access Routing**: Major authentication routing belongs in filters, not controller advice.

## 9. Real industry examples
* Centralized handling of validation failures, token expirations, or payment authorization failures across a web platform.

## 10. Common beginner mistakes
* **Logging exceptions incorrectly**: Forgetting to log the stack trace of unexpected 500 errors. Make sure you log unexpected errors using `logger.error("Description: ", ex)` so they can be diagnosed.
* **Swallowing exceptions**: Catching exceptions, returning a default object, and hiding the fact that a failure happened.

## 11. Interview questions
1. **What is `@RestControllerAdvice`?**
   * *Answer*: It is an annotation that combines `@ControllerAdvice` and `@ResponseBody`. It allows a class to apply intercepting `@ExceptionHandler` methods to all rest controllers globally.
2. **How does Spring choose which `@ExceptionHandler` to run if multiple match?**
   * *Answer*: Spring searches for the handler matching the closest class in the exception's inheritance hierarchy. If `NoteNotFoundException` extends `RuntimeException` which extends `Exception`, a matching handler for `NoteNotFoundException` will trigger first.

## 12. Things to inspect inside this repository
* `GlobalExceptionHandler.java` under the `exception` package.
* How `NoteService.java` throws `NoteNotFoundException` without importing web libraries.

## 13. Suggested experiments
* Send a GET request to `/notes/999` (an ID that does not exist). Compare the output structure against standard Spring Boot default error messages.

## 14. Next concept to study
[10 - Application Logging](10-logging.md)
