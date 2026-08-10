# 11 - External Configuration

External Configuration separates environment-specific parameters (like database credentials, timeouts, or pagination limits) from application code, allowing changes without recompilation.

---

## 1. What problem existed?
Before external configuration frameworks, parameters were hardcoded in code (magic numbers) or kept in proprietary text files loaded manually using `Properties.load()`.

## 2. Why was this concept invented?
Hardcoding values means changing a simple limit (like default page size) requires compiling, building, and deploying a new jar file. It also makes environment switching (Local vs Production) impossible without separate source builds. External configuration was invented to read settings from environment variables, command-line arguments, or property files at startup.

## 3. Traditional implementation before this concept existed
In Stage 8, pagination values were hardcoded inside the code:
```java
@RequestParam(defaultValue = "10") int size
```

## 4. Problems with the traditional implementation
* **Inflexibility**: Changing limits required rebuilding the code.
* **Lack of Centralization**: Config values were scattered across controllers.
* **No Type Safety**: Traditional manual property loaders returned strings that had to be manually cast, throwing runtime exceptions if formatting failed.

## 5. Modern Spring Boot implementation
Spring Boot enables type-safe configuration binding using `@ConfigurationProperties`. We map variables to fields in a standard class:
```java
@Configuration
@ConfigurationProperties(prefix = "app.notes")
public class NoteAppProperties {
    private int defaultPageSize = 10;
    private int maxPageSize = 50;
    // Getters and setters
}
```
Properties in `application.properties`:
```properties
app.notes.default-page-size=10
app.notes.max-page-size=50
```

## 6. How this project changed after introducing it
In Stage 9, we created `NoteAppProperties.java` and updated `application.properties`. We injected these properties into `NoteService` using constructor injection and bound the pagination logic to these limits.

## 7. Responsibilities of Configuration
* **Load Properties**: Aggregating configurations from multiple sources (properties, environment vars, yaml).
* **Type Conversion**: Automatically mapping properties into typed Java objects (e.g. converting "50" in text to `int`).
* **Environment Abstraction**: Resolving correct parameters based on active profiles.

## 8. Responsibilities Configuration should NEVER have
* **Orchestrate Business Workflows**: Configuration classes hold parameters; they should not run business logic.
* **Direct SQL querying**: Configuration should not load data properties from databases dynamically.

## 9. Real industry examples
* Configuring database connection limits, external service URLs, and api timeout limits across dev, staging, and production environments.

## 10. Common beginner mistakes
* **Hardcoding secrets**: Committing passwords, API keys, or JWT secrets directly to `application.properties` in version control (Git). Use environment placeholders like `${DB_PASSWORD}` instead.
* **Missing setters**: Forgetting to add setters to `@ConfigurationProperties` classes. Spring requires setter methods to inject bound configurations during bootstrap!

## 11. Interview questions
1. **What is the difference between `@Value` and `@ConfigurationProperties`?**
   * *Answer*: `@Value` is used to inject a single property value (flat binding), while `@ConfigurationProperties` binds hierarchical, grouped properties type-safely to a structured class, supporting validation and nested properties.
2. **What is Spring Boot's property loading priority?**
   * *Answer*: Command-line arguments override JVM system properties, which override OS environment variables, which override file-based `application.properties` (specifically local config folders override root folders).

## 12. Things to inspect inside this repository
* `NoteAppProperties.java` in the `config` package.
* `application.properties` in `src/main/resources/`.

## 13. Suggested experiments
* Start the application with a custom command line argument to override the max page size:
  ```bash
  ./mvnw spring-boot:run -Dspring-boot.run.arguments="--app.notes.max-page-size=5"
  ```
  Test the `/notes` API with a size parameter of 10. Verify that the returned list size is capped at 5 instead of 10.

## 14. Next concept to study
[12 - Dependency Injection](12-dependency-injection.md)
