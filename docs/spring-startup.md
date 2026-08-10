# Application Startup Trace

This document details the startup lifecycle of our Spring Boot Notes API. Understanding application startup is critical for debugging dependency injection issues, resolving bean circular dependencies, and optimizing application boot times.

---

## Startup Sequence Map

```mermaid
graph TD
    JVM[1. JVM Launch] --> Main[2. main Method]
    Main --> Run[3. SpringApplication.run]
    Run --> Env[4. Environment & Profiles Setup]
    Env --> Context[5. ApplicationContext Init]
    Context --> Scan[6. Component Scan]
    Scan --> BeansDef[7. Bean Definitions Registered]
    BeansDef --> BeansCreate[8. Bean Instantiation & Lifecycle]
    BeansCreate --> DI[9. Dependency Injection]
    DI --> Tomcat[10. Embedded Tomcat Startup]
    Tomcat --> Ready[11. Application Ready Event]
```

---

## Detailed Step-by-Step Startup Breakdown

### 1. JVM Launch
* **What Happens**: The user or process runner executes `java -jar notesapi.jar` or runs the main class. The OS loads the Java Virtual Machine (JVM).
* **Key Concept**: Classloaders load the bootstrap, extension, and application classes into the JVM's memory (metaspace).

### 2. The main() Entry Point
* **What Happens**: The JVM locates and executes the entry point method:
  ```java
  public static void main(String[] args) {
      SpringApplication.run(NotesapiApplication.class, args);
  }
  ```
* **Key Concept**: The execution thread enters our code framework.

### 3. SpringApplication.run() Execution
* **What Happens**: The static helper initializes a new `SpringApplication` instance and calls its non-static `run()` method.
* **Under the Hood**:
  * Deduces the web application type (starts a servlet container since Spring MVC is on the classpath).
  * Finds and loads all configured `SpringApplicationRunListener` instances via the `spring.factories` service loader.
  * Starts a startup stopwatch to measure boot time.

### 4. Environment & Profiles Setup
* **What Happens**: Spring reads active configuration profiles (e.g. `default` or `prod`), binds configuration sources, and sets up system properties.
* **Under the Hood**: Configures the `ConfigurableEnvironment`. Reads `application.properties` and parses environment variables.

### 5. ApplicationContext Initialization
* **What Happens**: Spring creates the container that will hold all Spring Beans, known as the `ApplicationContext` (specifically `AnnotationConfigServletWebServerApplicationContext` for standard Spring MVC web apps).
* **Under the Hood**: Prepares the context, loading fundamental infrastructure classes (like property sources and post-processors).

### 6. Component Scan
* **What Happens**: Spring scans the classpath for classes annotated with stereotypes indicating they should become managed beans.
* **Under the Hood**: The `@SpringBootApplication` annotation on `NotesapiApplication` encapsulates `@ComponentScan`. By default, Spring scans the package of the annotated class (`com.notesapi.notesapi`) and all of its sub-packages recursively.
* **Stereotypes Scanned**:
  * `@Component` (Generic bean)
  * `@Service` (Business service: `NoteService`)
  * `@Repository` (Data access: `NoteRepository`)
  * `@RestController` (Web controller: `NoteController` - wraps `@Controller` and `@ResponseBody`)
  * `@Configuration` (Configuration beans: `NoteAppProperties`)

### 7. Bean Definitions Registration
* **What Happens**: Before creating any objects, Spring reads the class metadata and registers "recipes" for how to build them. These are stored as `BeanDefinition` objects in a registry map.
* **Under the Hood**: At this stage, no actual class instances exist. The registry only contains names, types, scopes, and descriptions of what dependencies are needed (e.g. "NoteService needs NoteRepository and NoteAppProperties").

### 8. Bean Instantiation
* **What Happens**: Spring loops through all registered `BeanDefinition` entries and instantiates the singletons.
* **Under the Hood**: Creates instances of classes using reflection.
* **Order of Instantiation**: Spring must resolve dependencies first. Because `NoteController` needs `NoteService`, and `NoteService` needs `NoteRepository`, Spring creates them in topological order:
  1. `NoteAppProperties` (No dependencies)
  2. `NoteRepository` (No dependencies)
  3. `NoteService` (Instantiated using the repository and properties instances)
  4. `NoteController` (Instantiated using the service instance)

### 9. Dependency Injection & Lifecycle
* **What Happens**: Spring injects dependencies into each bean. Since we use constructor injection, instantiation and injection happen in the same step.
* **Lifecycle Hooks**: Once a bean is created and dependencies are wired, Spring runs lifecycle callbacks:
  * Performs `@PostConstruct` initializations.
  * Triggers `InitializingBean.afterPropertiesSet()`.
  * Runs any registered `BeanPostProcessor` beans to wrap objects in proxies (e.g. for logging, validation, transaction interceptors).

### 10. Embedded Tomcat Server Startup
* **What Happens**: The context is now populated with configured controller and service beans. The application context now instantiates and boots the embedded servlet container (Tomcat).
* **Under the Hood**: Tomcat starts up on port `8080`. The Spring `DispatcherServlet` is registered as a Servlet in the Tomcat engine, and mapped to `/` to catch all incoming requests.

### 11. Application Ready
* **What Happens**: The servlet container is running, resources are initialized, and the startup stopwatch stops.
* **Under the Hood**: Spring publishes the `ApplicationReadyEvent`. The console prints the classic log message:
  `Started NotesapiApplication in 2.603 seconds (process running for 3.95)`
* **Ready to Serve**: Tomcat starts listening to the TCP socket on port `8080` for client connections.
