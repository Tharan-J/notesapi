# 02 - Representational State Transfer (REST)

REST is an architectural style for designing networked applications, relying on a stateless, client-server, cacheable communications protocol (typically HTTP).

---

## 1. What problem existed?
In the early days of Web Services (late 1990s), RPC (Remote Procedure Call) and SOAP (Simple Object Access Protocol) were dominant. Applications exposed arbitrary methods like `getNoteById(int id)` or `delete_all_notes()`. This caused tightly coupled, complex API schemas where clients had to know specific procedure names and compile custom schemas (WSDL).

## 2. Why was this concept invented?
Roy Fielding introduced REST in his 2000 doctoral dissertation to define standard constraints for web applications. The goal was to make APIs resource-oriented, loose-coupled, scalable, and simple, using the uniform interface already provided by standard HTTP.

## 3. Traditional implementation before this concept existed
Web services used SOAP/WSDL or custom RPC XML payloads.
```xml
<!-- Example SOAP RPC Request -->
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/">
   <soapenv:Body>
      <m:GetNoteRequest xmlns:m="http://example.com/notes">
         <m:NoteId>5</m:NoteId>
      </m:GetNoteRequest>
   </soapenv:Body>
</soapenv:Envelope>
```

## 4. Problems with the traditional implementation
* **Strict Coupling**: If the server changed a method signature, all client code broke.
* **Heavy Payload Overhead**: XML wrappers and SOAP headers consumed massive bandwidth.
* **Complex Tooling**: Generating SOAP clients required specialized compilers and libraries.

## 5. Modern Spring Boot implementation
Spring MVC supports REST conventions through `@RestController` and routing annotations mapping URIs and HTTP methods directly to Java methods:
```java
@GetMapping("/notes/{id}") // Resource-oriented URI path variable
public ResponseEntity<NoteResponse> getNoteById(@PathVariable Long id) { ... }
```

## 6. How this project changed after introducing it
Instead of arbitrary endpoints like `/getNotes` or `/saveNote`, our endpoints are designed around the resource `/notes`:
* `GET /notes` - List/Query notes
* `GET /notes/{id}` - Retrieve a single note
* `POST /notes` - Create a note
* `PUT /notes/{id}` - Replace a note
* `PATCH /notes/{id}/favorite` - Update a sub-resource/attribute
* `DELETE /notes/{id}` - Delete a note

## 7. Responsibilities of REST
* **Resource Identification**: Resources are identified in requests (using URIs).
* **Statelessness**: Each request must contain all context needed to execute (no server session state).
* **Uniform Interface**: Interacting with resources using standard HTTP methods.

## 8. Responsibilities REST should NEVER have
* **Data Storage**: REST is a communication style; it does not store data.
* **Business Operations**: REST defines paths, not how calculations occur.

## 9. Real industry examples
* Stripe's REST API, where everything is structured around resources like `/v1/charges` or `/v1/customers`.
* AWS S3 REST API for managing object buckets.

## 10. Common beginner mistakes
* **Putting actions in URIs**: Exposing `/notes/create` or `/notes/{id}/delete`. In REST, the action is determined by the HTTP Verb, not the URI path.
* **Ignoring pluralization standards**: Mixing `/note` and `/notes`. Keep collection URIs plural (`/notes`).

## 11. Interview questions
1. **What are the key constraints of a RESTful architecture?**
   * *Answer*: Client-Server, Stateless, Cacheable, Uniform Interface, Layered System, and Code on Demand (optional).
2. **What is the difference between PATCH and PUT?**
   * *Answer*: PUT performs a complete replacement of the resource, while PATCH performs a partial update of specific fields.

## 12. Things to inspect inside this repository
* `NoteController.java`: Observe the mapping of different verbs to the `/notes` and `/notes/{id}` paths.

## 13. Suggested experiments
* Send a PATCH request to `/notes/1/favorite` with body `{"favorite": true}` and inspect the updated timestamp:
  ```bash
  curl -X PATCH -H "Content-Type: application/json" -d '{"favorite":true}' http://localhost:8080/notes/1/favorite
  ```

## 14. Next concept to study
[03 - Spring MVC Controller](03-controller.md)
