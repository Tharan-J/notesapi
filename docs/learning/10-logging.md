# 10 - Application Logging

Application Logging provides operational observability by recording application execution events, parameters, warning thresholds, and stack traces.

---

## 1. What problem existed?
Without structured logging, developers cannot track application behavior in production. When errors occur, they have no visibility into what parameters were received, which classes executed, or why an exception was thrown.

## 2. Why was this concept invented?
Using `System.out.println` is highly inefficient: it writes synchronously to the console, blocking application threads, lacks timestamps, does not capture thread names, and cannot be written to files or rotated. Logging frameworks were invented to provide asynchronous, formatted, level-based telemetry.

## 3. Traditional implementation before this concept existed
Developers used `System.out.println()` to log debug events:
```java
System.out.println("Processing note with ID: " + id); // Sync console write
```

## 4. Problems with the traditional implementation
* **Performance degradation**: `System.out.println` redirects to standard output stream, which synchronizes threads, causing massive bottlenecks under high throughput.
* **No levels**: You cannot disable debug prints in production without modifying code.
* **Unstructured**: No class names, timestamps, or thread details.

## 5. Modern Spring Boot implementation
Spring Boot uses the SLF4J (Simple Logging Facade for Java) api backed by the Logback logging engine. Loggers are declared static and final:
```java
private static final Logger logger = LoggerFactory.getLogger(NoteController.class);

@GetMapping("/{id}")
public ResponseEntity<NoteResponse> getNoteById(@PathVariable Long id) {
    logger.info("Received request to fetch note with ID: {}", id);
    ...
}
```

## 6. How this project changed after introducing it
In Stage 8, we imported `org.slf4j.Logger` and added logging telemetry across our controller endpoints and our global exception handler, allowing us to track API inputs, successes, and warning levels.

## 7. Responsibilities of Logging
* **Capture Execution Flow**: Recording entries and exits of major workflows.
* **Log Levels**: Standardizing levels to control log volume:
  * `TRACE` / `DEBUG`: Detailed telemetry for local developer troubleshooting.
  * `INFO`: Major system events (startup, user logins, completed operations).
  * `WARN`: Non-fatal issues (validation failures, fallback defaults applied).
  * `ERROR`: Critical failures requiring immediate attention (failed database queries, unhandled exceptions).

## 8. Responsibilities Logging should NEVER have
* **Mutate Application State**: Logging should never execute side-effects or alter variable values.
* **Store business audit records**: Audit trails (like financial ledgers) belong in a database table, not plain-text log files.

## 9. Real industry examples
* Writing application logs to a file directory, which are harvested by log collectors (like Fluentd or Logstash) and forwarded to central search dashboards (Elasticsearch/Kibana or Splunk).

## 10. Common beginner mistakes
* **String concatenation in log messages**: Writing `logger.debug("Loaded: " + note.getTitle())` instead of using placeholders: `logger.debug("Loaded: {}", note.getTitle())`. String concatenation instantiates a new string object *even if* the DEBUG log level is disabled, wasting heap memory!
* **Leaking sensitive data**: Logging passwords, credit card numbers, or Personal Identifiable Information (PII) in log streams.

## 11. Interview questions
1. **What is the difference between SLF4J and Logback?**
   * *Answer*: SLF4J is an abstraction facade (an interface API), while Logback is the concrete logging implementation. This decoupling allows you to switch logging providers (e.g. from Logback to Log4j2) without changing java import statements.
2. **Why should you use parameterized logging (e.g., `{}`)?**
   * *Answer*: Using placeholders prevents premature string concatenation. The string construction is deferred until the logging framework verifies that the target log level is active, saving CPU and memory cycles.

## 12. Things to inspect inside this repository
* `NoteController.java` logging declarations.
* `GlobalExceptionHandler.java` logging of warnings and errors.

## 13. Suggested experiments
* Look at `application.properties` and add the line:
  ```properties
  logging.level.com.notesapi.notesapi=DEBUG
  ```
  Restart the app, make a request, and check the console. You should now see the `DEBUG` logs printed.

## 14. Next concept to study
[11 - External Configuration](11-configuration.md)
