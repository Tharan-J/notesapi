# 06 - Repository Layer

The Repository Layer acts as a collection facade, mediating between domain entities and low-level data access/storage systems.

---

## 1. What problem existed?
If business classes interact directly with raw storage APIs (like writing local list mutations, SQL queries, or filesystem write streams), changing the storage technology forces a complete rewrite of the business code.

## 2. Why was this concept invented?
The Repository pattern was introduced by Eric Evans in *Domain-Driven Design* to emulate an in-memory collection of domain objects. It isolates all database operations (inserts, updates, queries) behind a simple interface, allowing business logic to remain completely agnostic of the persistence medium.

## 3. Traditional implementation before this concept existed
In Stage 3, the `NoteService` managed a local `CopyOnWriteArrayList` list and performed search filters directly on that list:
```java
// Logic + Storage mixed in Service
public List<Note> getNotes(...) {
    return notes.stream().filter(...).collect(Collectors.toList());
}
```

## 4. Problems with the traditional implementation
* **Tight Coupling to In-Memory Storage**: If we wanted to write notes to a MySQL database using JDBC, we would have to rewrite almost every method in `NoteService.java`.
* **Broken Single Responsibility**: The service had to manage both business invariants and collection storage threads.

## 5. Modern Spring Boot implementation
Spring Boot applications use repositories annotated with `@Repository` to encapsulate storage.
```java
@Repository
public class NoteRepository {
    // Manages low-level storage details (lists, databases, SQL, etc.)
}
```

## 6. How this project changed after introducing it
In Stage 4, we created `NoteRepository.java` to contain the `CopyOnWriteArrayList` list and ID sequences. `NoteService` delegates all data queries (`findAll`, `findById`, `save`, `deleteById`) to the repository, freeing the service of storage mechanics.

## 7. Responsibilities of a Repository Layer
* **Provide CRUD Abstractions**: Creating, Reading, Updating, and Deleting resources.
* **Map Storage Details**: Translating raw data rows (or JVM collections) to domain models.
* **Abstract Queries**: Providing query method signatures (e.g. `findById`).

## 8. Responsibilities a Repository Layer should NEVER have
* **Business Calculations**: Repositories should not decide if a note can be favorited or calculate validation constraints.
* **HTTP Context Parsing**: No knowledge of paths, HTTP status codes, or web requests.
* **DTO Mapping**: Repositories deal with entities (`Note`), not DTOs (`NoteRequest`/`NoteResponse`).

## 9. Real industry examples
* Spring Data JPA interfaces extending `ListCrudRepository` to communicate with PostgreSQL.
* MongoDB repositories communicating with Document Databases.

## 10. Common beginner mistakes
* **Putting Service Logic in Repositories**: Writing complex business calculations in database queries.
* **Returning DTOs from Repositories**: Creating repository methods that directly return `NoteResponse` classes. Keep the repository returning core domain models.

## 11. Interview questions
1. **What is the primary benefit of the Repository Pattern?**
   * *Answer*: It decouples the business logic layer from the data access layer, allowing the data storage technology (e.g. switching from local memory to an Oracle database) to change without modifying business rules.
2. **What is the difference between a Repository and a DAO (Data Access Object)?**
   * *Answer*: A DAO is a low-level abstraction around database tables and queries (data mapper). A Repository is a higher-level abstraction that emulates a collection of domain objects (often aggregating multiple DAOs).

## 12. Things to inspect inside this repository
* `NoteRepository.java`: Notice that it only deals with `Note` objects and knows nothing about DTOs or HTTP codes.

## 13. Suggested experiments
* Notice that `NoteRepository.save()` returns the saved object. Observe how this allows the service to retrieve database-generated fields (like the generated `id`) immediately after saving.

## 14. Next concept to study
[07 - Data Transfer Object (DTO)](07-dto.md)
