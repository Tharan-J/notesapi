# 01 - Hypertext Transfer Protocol (HTTP)

HTTP is the primary application-layer protocol used for communication on the Web. All REST APIs are built on top of HTTP.

---

## 1. What problem existed?
Before HTTP (and the Web), network protocols were either highly complex, proprietary, or designed for specialized tasks (like FTP for file transfer, or SMTP for email). There was no simple, stateless, human-readable protocol to retrieve hypertext resources dynamically across network nodes.

## 2. Why was this concept invented?
HTTP was invented by Tim Berners-Lee in 1989 to serve as a simple, stateless protocol for transferring documents (HTML, text, media) over a client-server architecture, utilizing TCP/IP.

## 3. Traditional implementation before this concept existed
Before TCP-based HTTP took over, data transfer relied on specialized network sockets or custom file sharing protocols (like Gopher). Developers had to write low-level C socket code to read binary packet streams, parse custom boundaries, and manually handle connections.

## 4. Problems with the traditional implementation
* **Complexity**: Writing low-level socket processing logic was tedious and error-prone.
* **Lack of Standardization**: Interoperability was poor; a client written for one system could rarely communicate with another.
* **No Metadata Support**: There was no standard way to send metadata (like content type, length, or authorization tokens) alongside raw data.

## 5. Modern Spring Boot implementation
Spring Boot encapsulates HTTP parsing entirely. It uses an embedded web server (Tomcat) to read raw HTTP streams and map them to Spring's web abstractions (like `@RequestMapping` and `ResponseEntity`).
```java
@GetMapping("/notes")
public ResponseEntity<List<NoteResponse>> getNotes() {
    return ResponseEntity.ok(notes); // Generates HTTP 200 OK
}
```

## 6. How this project changed after introducing it
Our entry point class `NoteController.java` utilizes HTTP mapping annotations (`@GetMapping`, `@PostMapping`, etc.) to bind Java methods to incoming HTTP methods and URIs.

## 7. Responsibilities of HTTP
* **Transport Metadata**: Transferring headers (e.g. `Content-Type`, `Authorization`).
* **Define Operations**: Structuring requests using verbs (GET, POST, PUT, DELETE, PATCH).
* **Provide Status Feedback**: Informing clients of results using status codes (200, 201, 400, 404, 500).

## 8. Responsibilities HTTP should NEVER have
* **Business Logic**: HTTP must never decide *how* a note is updated or stored.
* **Database Queries**: HTTP layers should never directly execute SQL.

## 9. Real industry examples
* RESTful web APIs (like GitHub API, Stripe API, or our Notes API).
* Web browsers requesting HTML, CSS, and JS files from web servers.

## 10. Common beginner mistakes
* **Misusing HTTP Verbs**: Using `GET` to delete resources (e.g. `GET /notes/delete?id=1`), which violates HTTP spec guidelines since GET must remain idempotent and safe.
* **Returning incorrect status codes**: Returning `200 OK` for creation actions that should return `201 Created`, or returning `200 OK` when an error actually occurred (e.g., body containing `{"error": "not found"}`).

## 11. Interview questions
1. **What is the difference between POST and PUT?**
   * *Answer*: POST is used to create a new resource where the server decides the ID (non-idempotent). PUT is used to create or replace a resource at a specific URI where the client knows the ID (idempotent).
2. **What does it mean for an HTTP method to be idempotent?**
   * *Answer*: An HTTP method is idempotent if executing it multiple times yields the same system state as executing it once (e.g., GET, PUT, DELETE, PATCH). POST is not idempotent.

## 12. Things to inspect inside this repository
* `NoteController.java` annotations: `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, `@DeleteMapping`.
* The use of `ResponseEntity` to control the HTTP status code (e.g., `HttpStatus.CREATED` or `ResponseEntity.noContent()`).

## 13. Suggested experiments
* Start the application and make a GET request to `/notes`.
* Try sending a POST request to `/notes` using curl and inspect the headers returned by the server:
  ```bash
  curl -i -X POST -H "Content-Type: application/json" -d '{"title":"Test","content":"Body"}' http://localhost:8080/notes
  ```

## 14. Next concept to study
[02 - Representational State Transfer (REST)](02-rest.md)
