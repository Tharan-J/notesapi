# 04 - Domain Model

A Domain Model represents the core business entities and rules of your application. It encapsulates the state and behavior of the real-world resources you are managing.

---

## 1. What problem existed?
In early development stages (like our Stage 1), developers represented data using unstructured data containers like `Map<String, Object>` or lists of primitive arrays.

## 2. Why was this concept invented?
Unstructured maps offer no type safety and no compile-time checks. A developer could easily misspell a key (e.g. `title` as `tite` or `favorite` as `isFavorite`), leading to silent runtime bugs. The domain model was invented to encapsulate state, provide type safety, enforce relationships, and establish compile-time validation.

## 3. Traditional implementation before this concept existed
In Stage 1, we stored notes in a Map:
```java
Map<String, Object> newNote = new LinkedHashMap<>();
newNote.put("id", 1L);
newNote.put("title", "My Note");
// Any typo in the string keys would bypass compiler checks
```

## 4. Problems with the traditional implementation
* **Lack of Type Safety**: Reading values required manual type casting: `String title = (String) note.get("title");`.
* **Zero Encapsulation**: Any class could modify any field in the map without validation checks.
* **No Schema Contract**: It was impossible to know what properties a note had without tracing all database inserts and reads.

## 5. Modern Spring Boot implementation
We model our business resources using Plain Old Java Objects (POJOs) containing typed fields, getters, setters, and constructors:
```java
public class Note {
    private Long id;
    private String title;
    private String content;
    private Boolean favorite;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Getters and setters
}
```

## 6. How this project changed after introducing it
In Stage 2, we created `Note.java` in the `model` package. We refactored `NoteController` to store and return `Note` objects instead of `Map` objects, introducing clean type-safe compiling.

## 7. Responsibilities of a Domain Model
* **Encapsulate State**: Representing attributes of the resource (`id`, `title`, etc.) securely.
* **Define Domain Identity**: Uniquely identifying a resource instance (using fields like `id`).
* **Represent Domain Integrity**: Guaranteeing core entity constraints.

## 8. Responsibilities a Domain Model should NEVER have
* **API Serialization Details**: Domain models should not concern themselves with JSON formatting rules (which belong in DTOs).
* **HTTP Routing/Mapping**: No knowledge of web endpoints or controllers.
* **Persistence Logic**: Entities should not know *how* they are stored (no queries inside the model).

## 9. Real industry examples
* A `User` class representing a customer.
* An `Account` class encapsulating account balances and overdraft rules.

## 10. Common beginner mistakes
* **Putting Database Logic inside Models**: Writing active record-like persistence methods inside the entity.
* **Leaking models to REST controllers directly**: Exposing internal entities as API inputs/outputs instead of mapping them through DTOs.

## 11. Interview questions
1. **What is a POJO?**
   * *Answer*: A Plain Old Java Object is an ordinary Java object that does not extend any special framework class or implement restrictive enterprise interfaces.
2. **What is the difference between a Rich Domain Model and an Anemic Domain Model?**
   * *Answer*: An Anemic Domain Model contains only fields, getters, and setters with no business logic. A Rich Domain Model embeds business rules and state transitions directly within the entity methods.

## 12. Things to inspect inside this repository
* `Note.java` under the `model` package: Note the field types, constructor, and lack of framework annotations.

## 13. Suggested experiments
* Add a new field, e.g., `author` (String), to the `Note` class. See how the Java compiler instantly flags all compile errors in classes using the constructor, demonstrating the safety of structured domain objects over Maps.

## 14. Next concept to study
[05 - Service Layer](05-service.md)
