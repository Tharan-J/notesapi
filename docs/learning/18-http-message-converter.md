# 18 - HttpMessageConverter

HttpMessageConverter is an interface in Spring MVC used to convert HTTP request bodies into Java objects (deserialization) and serialize Java objects back into HTTP response bodies.

---

## 1. What problem existed?
HTTP body streams are raw text (or binary data). Java objects live in the JVM heap as structured references. There was no standard way to automatically translate between network string formats (JSON, XML, Protobuf) and Java objects based on client request headers.

## 2. Why was this concept invented?
Instead of forcing developers to write manual JSON readers/writers in every endpoint, `HttpMessageConverter` was created. It checks client headers (like `Content-Type` and `Accept`) and automatically selects the correct converter (e.g. Jackson for JSON, JAXB for XML) to serialize or deserialize payloads.

## 3. Traditional implementation before this concept existed
In raw servlet code, developers wrote manual serialization logic for every request:
```java
// Manual JSON serialization using a writer
PrintWriter out = response.getWriter();
out.print("{");
out.print("\"id\":" + note.getId() + ",");
out.print("\"title\":\"" + note.getTitle() + "\"");
out.print("}");
```

## 4. Problems with the traditional implementation
* **Boilerplate**: Massive code written just for string building.
* **Error-prone**: Missing a comma or quotation mark produced malformed JSON.
* **Inflexible**: If a client requested XML (`Accept: application/xml`) instead of JSON, the developer had to rewrite the mapping logic to support both.

## 5. Modern Spring Boot implementation
Spring Boot automatically registers a list of default message converters, including `MappingJackson2HttpMessageConverter` (since Jackson is on the classpath by default).
* If a request has `@RequestBody` and `Content-Type: application/json`, the converter deserializes the JSON string to a Java object.
* If a method has `@ResponseBody` (or `@RestController`), the converter serializes the returned Java object to a JSON string and sets `Content-Type: application/json` on the response.
```java
@PostMapping
public ResponseEntity<NoteResponse> createNote(@RequestBody NoteRequest request) {
    // Input is deserialized to NoteRequest automatically
    // Output NoteResponse is serialized to JSON string automatically
}
```

## 6. How this project changed after introducing it
Every time we interact with our API (creating notes, retrieving list results), Spring's message converters automatically handle translation. We deal with clean Java classes (`NoteRequest`, `NoteResponse`), and the client receives standard JSON arrays and objects.

## 7. Responsibilities of HttpMessageConverter
* **Read Requests**: Reading HTTP body input streams and instantiating Java classes.
* **Write Responses**: Serializing Java output objects and writing them to the servlet output stream.
* **Content Negotiation**: Checking client headers (`Content-Type`, `Accept`) to select the appropriate data converter.

## 8. Responsibilities HttpMessageConverter should NEVER have
* **Compute Business Logic**: Converters serialize data; they should not validate business rules.
* **Route Requests**: Mapping URLs belongs in `HandlerMapping`.

## 9. Real industry examples
* Automatically serving XML responses to legacy clients and JSON responses to modern frontend clients based on the `Accept` header.

## 10. Common beginner mistakes
* **Missing getters/setters**: Leaving out getter methods in DTOs. Jackson (used by the default converter) relies on getter methods to serialize Java fields. If getters are missing, the client will receive empty JSON objects `{}` or Spring will throw a serialization exception!
* **Sending wrong content headers**: Sending a JSON body but setting `Content-Type: text/plain`. The converter will fail to find a match and throw an HTTP 415 Unsupported Media Type.

## 11. Interview questions
1. **How does Content Negotiation work in Spring MVC?**
   * *Answer*: When a client requests an API, it sends an `Accept` header (e.g. `application/json` or `application/xml`). Spring Web loops through registered `HttpMessageConverters` to find a converter that supports both the returned Java type and the requested media type, selecting it to write the response.
2. **What exception is thrown if Spring cannot parse the incoming request body?**
   * *Answer*: It throws `HttpMessageNotReadableException`, which usually maps to a 400 Bad Request.

## 12. Things to inspect inside this repository
* `NoteResponse.java`: Observe the getters. Note how their names match the keys returned in the JSON payload, showing that Jackson serializes fields by inspecting bean properties.

## 13. Suggested experiments
* Try sending a POST request containing a malformed JSON string (e.g., missing a closing brace):
  ```bash
  curl -X POST -H "Content-Type: application/json" -d '{"title": "Test"' http://localhost:8080/notes
  ```
  Inspect the exception caught by `GlobalExceptionHandler`.

## 14. Next concept to study
[19 - Jackson ObjectMapper](19-jackson.md)
