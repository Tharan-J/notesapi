# 19 - Jackson ObjectMapper

Jackson's `ObjectMapper` is the primary Java library used to serialize Java objects into JSON strings and deserialize JSON strings back into Java classes.

---

## 1. What problem existed?
Java objects are complex graphs in JVM memory, while JSON is a plain text hierarchical key-value format. Translating between these formats requires scanning class fields using runtime reflection, mapping data types (like mapping text to `LocalDateTime`), and constructing target representations.

## 2. Why was this concept invented?
The `ObjectMapper` was invented by the Jackson team to provide a high-performance, flexible JSON parser. It parses JSON streams using reflection, respects getter/setter bean conventions, and converts primitive and complex types automatically.

## 3. Traditional implementation before this concept existed
Developers used low-level tokenizers or manual string builders:
```java
// Manual JSON serialization
StringBuilder json = new StringBuilder();
json.append("{");
json.append("\"title\":\"").append(note.getTitle()).append("\",");
json.append("\"createdAt\":\"").append(note.getCreatedAt().toString()).append("\"");
json.append("}");
```

## 4. Problems with the traditional implementation
* **Fragility**: Escaping special characters (like quotes or newlines inside a note's content) manually was incredibly difficult and prone to bugs.
* **No Type Mapping**: Converting date strings to `LocalDateTime` required writing manual parsing formatters in every single controller.
* **Performance**: Custom reflection code was slow and unoptimized compared to dedicated parser bytecode generation.

## 5. Modern Spring Boot implementation
Spring Boot automatically configures and registers a single instance of `ObjectMapper` as a Spring Bean. It registers modules like `JavaTimeModule` automatically so that Java 8+ Date/Time classes (like `LocalDateTime`) are parsed and serialized correctly.
```java
// Spring Boot auto-configures:
ObjectMapper mapper = new ObjectMapper();
mapper.registerModule(new JavaTimeModule());
```

## 6. How this project changed after introducing it
In our application, Jackson is invoked implicitly by the message converter. When we post a note, Jackson parses the JSON body stream into `NoteRequest`. When returning responses, Jackson serializes the `NoteResponse` (including its `createdAt` and `updatedAt` dates) into a formatted JSON string.

## 7. Responsibilities of ObjectMapper
* **Serialization**: Converting Java objects to JSON strings (`writeValueAsString`).
* **Deserialization**: Parsing JSON strings to Java classes (`readValue`).
* **Configuration Binding**: Respecting JSON customization annotations (like `@JsonProperty` or `@JsonIgnore`).

## 8. Responsibilities ObjectMapper should NEVER have
* **Input Validation**: Jackson parses the structure; it does not check if fields conform to business rules (which belongs to JSR-380 validation).
* **HTTP Routing**: Jackson has no knowledge of network ports, routes, or HTTP verbs.

## 9. Real industry examples
* Serializing messages sent to Kafka queues or Redis caches as JSON.
* Parsing JSON configurations from external third-party API payloads.

## 10. Common beginner mistakes
* **Missing No-Arg Constructor**: Forgetting to define a no-argument constructor in DTO classes. Jackson needs a no-arg constructor to instantiate the object using reflection before injecting values into fields!
* **LocalDate Parsing Failures**: Trying to parse standard Date structures without registering the Java Time module, leading to `InvalidDefinitionException`.

## 11. Interview questions
1. **How does Jackson serialize objects?**
   * *Answer*: By default, Jackson uses reflection to find all public getter methods or fields. It translates the property name (e.g. `getTitle()` -> `title`) and outputs the key and return value into a JSON string.
2. **How do you ignore a field during JSON serialization in Spring?**
   * *Answer*: By annotating the field or getter with `@JsonIgnore`. This prevents Jackson from writing it to the JSON string.

## 12. Things to inspect inside this repository
* `NoteResponse.java`: Observe the `createdAt` and `updatedAt` properties. Notice that they are typed as `LocalDateTime` and are formatted as standard ISO-8601 strings in the JSON output, showing Jackson's Java Time module in action.

## 13. Suggested experiments
* Inject `ObjectMapper` into a test or a dummy service. Use it to manually serialize a `NoteResponse` object and print the result string using a log statement.
  ```java
  String json = objectMapper.writeValueAsString(noteResponseObject);
  ```

## 14. Next concept to study
[20 - Project Retrospective](20-project-retrospective.md)
