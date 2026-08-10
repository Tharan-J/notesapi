# 12 - Dependency Injection (DI)

Dependency Injection is a software design pattern where objects do not create their dependencies; instead, their dependencies are passed to them by an external assembler (the IoC container).

---

## 1. What problem existed?
When classes manually instantiate their dependencies (e.g. `private final NoteService service = new NoteService()`), they are tightly coupled to specific implementations. This makes replacing implementations or mocking classes for unit tests impossible.

## 2. Why was this concept invented?
Inversion of Control (IoC) and Dependency Injection were invented to achieve loose coupling. Instead of a class controlling *how* it gets its dependencies, it declares what it needs (usually in a constructor), letting the framework supply the instances at runtime.

## 3. Traditional implementation before this concept existed
In Stage 8, `NoteController` constructed `NoteService` directly:
```java
public class NoteController {
    private final NoteService noteService = new NoteService();
}
```

## 4. Problems with the traditional implementation
* **Impossible to Test**: If `NoteService` communicated with a real SQL database, we could not unit test `NoteController` without connecting to a live database, because `NoteService` was hardcoded inside.
* **Violates OCP**: If we wanted to replace `NoteRepository` with a `DatabaseNoteRepository`, we would have to modify `NoteService.java` to instantiate the new class.
* **Component Lifetime Control**: We cannot share a single instance of a repository (singleton) easily across multiple services without creating complex singleton design pattern boilerplate.

## 5. Modern Spring Boot implementation
We declare dependencies as `private final` fields and inject them via the constructor:
```java
@Service
public class NoteService {
    private final NoteRepository noteRepository;
    private final NoteAppProperties noteAppProperties;

    // Constructor Injection (Spring Boot automatically wires these dependencies)
    public NoteService(NoteRepository noteRepository, NoteAppProperties noteAppProperties) {
        this.noteRepository = noteRepository;
        this.noteAppProperties = noteAppProperties;
    }
}
```

## 6. How this project changed after introducing it
In Stage 9, we removed all manual instantiation (`new NoteService()`, `new NoteRepository()`). We annotated the classes as Spring components and added constructors to wire the controller, service, repository, and properties together.

## 7. Responsibilities of Dependency Injection
* **Instantiate Beans**: Resolving object graph relationships and creating instances.
* **Resolve Dependencies**: Matching requested types to active beans.
* **Manage Lifecycles**: Handling object initialization and teardown hook triggers.

## 8. Responsibilities Dependency Injection should NEVER have
* **Orchestrate Business Rules**: The DI container constructs the objects; it should not execute business calculations.
* **Perform Route Mapping**: Class dependency management is separate from URL routing paths.

## 9. Real industry examples
* Guice, Dagger, Spring Framework IoC Container.
* Swapping a mock repository for unit tests, and a JPA repository for production runtime.

## 10. Common beginner mistakes
* **Using `@Autowired` on fields**: Declaring `@Autowired private NoteService service;` directly on fields. Field injection is discouraged because it hides dependencies, tightly couples code to Spring container context, and makes instantiating classes in plain unit tests impossible. Use constructor injection instead.
* **Circular Dependencies**: Structuring components where Class A depends on Class B, and Class B depends on Class A. Spring will fail to boot because it cannot resolve which bean to create first.

## 11. Interview questions
1. **Why is constructor injection preferred over field injection?**
   * *Answer*: Constructor injection ensures that class dependencies are immutable (using `final`), guarantees that the object cannot be instantiated in an uninitialized state, and allows running unit tests without booting a Spring container (just pass mocks in the constructor).
2. **What happens if multiple beans of the same type exist in the context?**
   * *Answer*: Spring will throw a `NoUniqueBeanDefinitionException` at startup. You must resolve this by using `@Qualifier("beanName")`, declaring one bean as `@Primary`, or naming variables to match bean identifiers.

## 12. Things to inspect inside this repository
* `NoteController.java` constructor.
* `NoteService.java` constructor.

## 13. Suggested experiments
* Open `NoteService.java` and remove the `NoteRepository` argument from the constructor. Observe the compiler error, demonstrating how constructor injection enforces class invariants.

## 14. Next concept to study
[13 - Spring Beans](13-beans.md)
