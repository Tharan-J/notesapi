# 14 - Component Scanning

Component Scanning is the process where Spring scans your application packages to discover classes decorated with stereotype annotations, registering them as bean definitions.

---

## 1. What problem existed?
Before automated scanning, every bean in the application had to be declared manually in XML files or Java configurations. In large applications, these configuration files grew to thousands of lines, causing maintenance headaches.

## 2. Why was this concept invented?
Component scanning was invented to enable **Convention over Configuration**. Instead of writing explicit wiring recipes for every object, developers decorate classes with annotations, and Spring discovers and wires them automatically at startup based on package hierarchies.

## 3. Traditional implementation before this concept existed
In early Spring applications, developers declared every component inside `beans.xml`:
```xml
<bean id="noteRepository" class="com.notesapi.repository.NoteRepository"/>
<bean id="noteService" class="com.notesapi.service.NoteService"/>
<!-- Every new class required a new XML declaration block -->
```

## 4. Problems with the traditional implementation
* **Configuration Overhead**: Adding a class required updating configuration files.
* **Sync Errors**: Spelling errors in class paths inside XML declarations caused runtime boot failures.
* **Refactoring pain**: Renaming packages broke XML references, which was hard for early IDEs to track.

## 5. Modern Spring Boot implementation
Spring Boot uses `@SpringBootApplication` which includes `@ComponentScan` implicitly. By default, Spring scans all classes in the main application class package (`com.notesapi.notesapi`) and its sub-packages:
```java
@SpringBootApplication // Includes @ComponentScan automatically
public class NotesapiApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotesapiApplication.class, args);
    }
}
```

## 6. How this project changed after introducing it
In Stage 9, when we booted our application, Spring scanned the packages `com.notesapi.notesapi.controller`, `service`, `repository`, and `config`. It automatically discovered our annotations, registered them in the application context, and resolved their constructor requirements.

## 7. Responsibilities of Component Scanning
* **Traverse Packages**: Scanning target directories recursively.
* **Detect Stereotypes**: Locating classes annotated with `@Component`, `@Service`, `@Repository`, etc.
* **Build Definitions**: Registering discovered metadata into the bean factory.

## 8. Responsibilities Component Scanning should NEVER have
* **Instantiate beans directly**: Scanning only identifies classes and registers definitions; actual bean instantiation happens later in the context lifecycle.
* **Validate business invariants**: Component scan has no business logic context.

## 9. Real industry examples
* Automatic initialization of API controllers and repositories when scaling microservices.

## 10. Common beginner mistakes
* **Placing classes outside the scan package**: Placing a controller in `com.notesapi.someotherpackage`. Since it is outside the root package of `NotesapiApplication` (`com.notesapi.notesapi`), Spring will not scan it. The API endpoints will return 404 because Spring never registers the bean!
* **Over-scanning**: Explicitly scanning massive libraries or root packages (like `com`), which degrades startup performance.

## 11. Interview questions
1. **What packages are scanned by default in a Spring Boot application?**
   * *Answer*: The package containing the class annotated with `@SpringBootApplication` and all of its child sub-packages.
2. **How can you scan packages outside the default package?**
   * *Answer*: By using `@ComponentScan(basePackages = {"com.package1", "com.package2"})` or using `@SpringBootApplication(scanBasePackages = "com.other")`.

## 12. Things to inspect inside this repository
* `NotesapiApplication.java`: Observe that it sits in the root package `com.notesapi.notesapi` so that it automatically scans `controller`, `service`, `repository`, `exception`, and `config`.

## 13. Suggested experiments
* Temporarily move `NoteRepository.java` to a new package outside of `com.notesapi.notesapi` (e.g. `com.outside.repository`). Try running the application. Observe the startup error: Spring will throw a `NoSuchBeanDefinitionException` because it cannot locate `NoteRepository` to inject into `NoteService`.

## 14. Next concept to study
[15 - DispatcherServlet](15-dispatcherservlet.md)
