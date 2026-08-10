# 13 - Spring Beans

A Spring Bean is an object that is instantiated, assembled, and managed by the Spring IoC Container.

---

## 1. What problem existed?
Managing object lifecycles (creation, configuration, sharing, destruction) manually in a large application is complex. Developers had to write custom factories, singletons, and memory pools, leading to thread-safety bugs and boilerplate.

## 2. Why was this concept invented?
Spring Beans were introduced to centralize object lifecycle management. Instead of writing custom factories, the developer marks classes as managed components (beans), letting Spring handle singleton lifetimes, thread-safety scoping, and startup/shutdown hooks.

## 3. Traditional implementation before this concept existed
Developers manually implemented the Singleton Design Pattern:
```java
public class NoteRepository {
    private static NoteRepository instance;
    private NoteRepository() {}
    public static synchronized NoteRepository getInstance() {
        if (instance == null) {
            instance = new NoteRepository();
        }
        return instance;
    }
}
```

## 4. Problems with the traditional implementation
* **Boilerplate**: Singleton pattern requires private constructors and static access methods in every class.
* **Testing Obstacles**: Hardcoded static singleton access makes mocking dependencies for testing extremely difficult.
* **Classloader issues**: In complex servlet containers, static fields can leak memory or cause duplicate instances across classloaders.

## 5. Modern Spring Boot implementation
Any class annotated with a stereotype (like `@Component`, `@Service`, `@Repository`, `@RestController`) or registered in a `@Configuration` class using `@Bean` is managed by Spring as a bean:
```java
@Repository
public class NoteRepository { ... }
```

## 6. How this project changed after introducing it
In Stage 9, we annotated `NoteRepository` with `@Repository`, `NoteService` with `@Service`, and `NoteController` with `@RestController`. These classes are now registered as beans.

## 7. Responsibilities of Spring Beans
* **Declare Component Stereotypes**: Binds class roles (presentation, logic, data).
* **Define Lifecycles**: Executing initialization callbacks (`@PostConstruct`) and destruction hooks (`@PreDestroy`).
* **Manage Scopes**: Determining bean instance count across threads and sessions.

## 8. Responsibilities Spring Beans should NEVER have
* **Represent Dynamic Request State**: Data payloads (like `NoteRequest` or `NoteResponse`) are short-lived request payloads, not managed Spring beans.
* **Database Entity Representation**: Domain entities (like `Note`) represent table rows, not system singleton services.

## 9. Real industry examples
* Service beans, Controller beans, Database connection pools, RestTemplates, ObjectMapper configurations.

## 10. Common beginner mistakes
* **Registering Short-Lived Objects as Beans**: Putting `@Component` on a `Note` model or a `NoteRequest` DTO. Beans should represent stateless system components, not data containers containing variable user inputs.
* **Assuming Beans are Thread-Safe**: By default, Spring beans are **singletons** (one instance shared across the entire application). If a bean contains mutable instance variables, it will suffer from race conditions and data corruption under high concurrent request volume!

## 11. Interview questions
1. **What are the different scopes of a Spring Bean?**
   * *Answer*:
     * `singleton` (default): One instance per Spring container.
     * `prototype`: A new instance is created every time it is requested.
     * `request`: One instance per HTTP request (Web applications only).
     * `session`: One instance per HTTP session (Web applications only).
     * `application`: One instance per ServletContext runtime.
2. **What is the difference between `@Component` and `@Bean`?**
   * *Answer*: `@Component` is a class-level annotation used for automatic component scanning. `@Bean` is a method-level annotation used inside `@Configuration` classes, typically to register third-party library classes (which you cannot annotate directly with `@Component`).

## 12. Things to inspect inside this repository
* Stereotypes: `@RestController` in `NoteController.java`, `@Service` in `NoteService.java`, `@Repository` in `NoteRepository.java`, `@Configuration` in `NoteAppProperties.java`.

## 13. Suggested experiments
* Inject `NoteRepository` into two different test files or classes. Print their hash codes. Observe that the hash codes are identical, verifying that Spring serves the exact same singleton instance.

## 14. Next concept to study
[14 - Component Scanning](14-component-scan.md)
