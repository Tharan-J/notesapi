# 03 - Spring MVC Controller

A Controller in Spring MVC acts as the presentation coordinator, intercepting HTTP requests, parsing parameters, delegating work to services, and wrapping response data.

---

## 1. What problem existed?
In low-level Java web frameworks, developers had to write separate servlet classes for every path, manually parse strings from `request.getParameter()`, cast path variables, configure web routing in `web.xml`, and write JSON string serializers manually.

## 2. Why was this concept invented?
The Controller was invented as part of the MVC pattern to isolate HTTP request routing and request parsing from business logic. Spring MVC's annotation-driven controllers were introduced to allow standard POJOs to act as web handlers without subclassing servlet classes.

## 3. Traditional implementation before this concept existed
In traditional Servlets, request parameters had to be fetched and parsed manually:
```java
public class OldNoteServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String idStr = req.getPathInfo().substring(1); // manual parsing
        long id = Long.parseLong(idStr); 
        Note note = database.find(id);
        resp.setContentType("application/json");
        resp.getWriter().write("{\"title\":\"" + note.getTitle() + "\"}"); // manual JSON serialization
    }
}
```

## 4. Problems with the traditional implementation
* **Boilerplate**: Massive code written just for string conversions and exception handling.
* **Tight Coupling**: Code is tightly coupled to servlet APIs (`HttpServletRequest`), making unit tests difficult.
* **No Unified Parsing**: Every servlet had its own parsing, validation, and error management strategies.

## 5. Modern Spring Boot implementation
Spring Boot uses `@RestController` (combines `@Controller` and `@ResponseBody`) to expose REST endpoints with automatic JSON serialization and path/parameter extraction:
```java
@RestController
@RequestMapping("/notes")
public class NoteController {
    
    @GetMapping("/{id}")
    public ResponseEntity<NoteResponse> getNoteById(@PathVariable Long id) { ... }
}
```

## 6. How this project changed after introducing it
In Stage 1, all application capabilities (handling HTTP request routing, pagination mapping, storage lookup, and manual string validation) were combined inside the `NoteController` class. In subsequent stages, we refactored the controller to only handle routing, DTO extraction, validation invocation, and HTTP status framing.

## 7. Responsibilities of a Controller
* **Route Mapping**: Matching incoming HTTP request methods and URIs.
* **Parameter Binding**: Binding path variables, headers, body, and query parameters to typed Java parameters.
* **HTTP Framing**: Packaging output data, headers, and status codes using `ResponseEntity`.

## 8. Responsibilities a Controller should NEVER have
* **Business Logic**: Controllers should never compute business rules.
* **Direct Database Queries**: Controllers must never execute database storage queries directly.
* **Transactional Management**: Database transactions should be declared at the service layer, not controller.

## 9. Real industry examples
* Spring REST controllers mapping endpoints for payment checkouts or user logins.
* Controllers mapping API requests to search indexes.

## 10. Common beginner mistakes
* **Putting Business Logic in Controllers**: Writing sorting, calculations, or complex filters in the controller. Keep controllers thin; delegate to services.
* **Returning raw entities**: Returning internal database entities directly instead of using DTOs.

## 11. Interview questions
1. **What is the difference between `@Controller` and `@RestController`?**
   * *Answer*: `@Controller` is used to return a view name (like HTML template page) in traditional MVC. `@RestController` is a convenience annotation that registers `@Controller` and automatically appends `@ResponseBody` to all methods, meaning the return values are serialized directly into the HTTP response body (usually as JSON).
2. **What does `@PathVariable` do?**
   * *Answer*: It binds a URI template placeholder variable (e.g. `/notes/{id}`) to a method parameter.

## 12. Things to inspect inside this repository
* `NoteController.java`: Observe the mapping of parameters using `@RequestParam`, `@PathVariable`, and `@RequestBody`.

## 13. Suggested experiments
* Try removing `@RestController` and replacing it with `@Controller`. Run the app and try requesting `/notes`. Observe what happens (it will fail because Spring will try to find a view template name matching the returned list).

## 14. Next concept to study
[04 - Domain Model](04-model.md)
