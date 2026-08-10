# 15 - DispatcherServlet

The DispatcherServlet is the central dispatcher and front controller of a Spring MVC application, coordinating the routing and processing of all incoming HTTP requests.

---

## 1. What problem existed?
In early servlet-based architectures, developers had to register every URI endpoint in `web.xml` and map it to a separate servlet class. This resulted in duplicate cross-cutting concern configurations (like security, encoding, and error reporting) across dozens of servlets.

## 2. Why was this concept invented?
The **Front Controller Design Pattern** was introduced to channel all web requests through a single gateway. The `DispatcherServlet` acts as this gateway, handling all shared tasks (locale resolution, theme resolution, request parsing) and delegate routing to individual application handlers (Controllers).

## 3. Traditional implementation before this concept existed
In traditional servlet applications, every endpoint had its own mapping in `web.xml`:
```xml
<servlet>
    <servlet-name>NoteServlet</servlet-name>
    <servlet-class>com.notesapi.servlet.NoteServlet</servlet-class>
</servlet>
<servlet-mapping>
    <servlet-name>NoteServlet</servlet-name>
    <url-pattern>/notes/*</url-pattern>
</servlet-mapping>
<!-- Hundreds of mappings populated this configuration -->
```

## 4. Problems with the traditional implementation
* **Configuration bloat**: The `web.xml` file became massive and hard to manage.
* **Duplication**: Every servlet had to duplicate code for parsing query parameters, logging requests, verifying headers, and mapping exceptions.
* **Lack of flexibility**: Dynamic URL matching patterns were extremely difficult to configure.

## 5. Modern Spring Boot implementation
Spring Boot automatically registers the `DispatcherServlet` and maps it to the root path (`/`). You don't have to write any configuration; it is ready out-of-the-box when you include the Spring Web dependency.
```java
// Spring Boot auto-configures and registers:
// dispatcherServlet -> mapping to "/"
```

## 6. How this project changed after introducing it
Every HTTP request we make (e.g. `GET /notes` or `DELETE /notes/1`) hits the single `DispatcherServlet` instance. The servlet routes the request, serializes JSON payloads, invokes validation, and maps exceptions automatically.

## 7. Responsibilities of DispatcherServlet
* **Front Controller**: Intercepting all incoming HTTP requests.
* **Coordinate Pipeline**: Querying `HandlerMapping` and `HandlerAdapter` to execute controllers.
* **View/Response Resolution**: Routing outputs to `HttpMessageConverters` to produce HTTP responses.

## 8. Responsibilities DispatcherServlet should NEVER have
* **Contain Routing Mappings**: It routes requests but does not keep routing recipes itself; it delegates this map lookup to `HandlerMapping`.
* **Execute Business Logic**: It coordinates web mechanics, not notes calculations.

## 9. Real industry examples
* Spring WebMVC applications, where `DispatcherServlet` manages request lifecycles.

## 10. Common beginner mistakes
* **Overriding mappings incorrectly**: Modifying context path variables in configurations without understanding how it shifts `DispatcherServlet` mapping pathways.
* **Confusing it with Tomcat**: DispatcherServlet is a standard Java Servlet *running inside* a servlet container (like Tomcat). Tomcat manages network ports and threads; DispatcherServlet manages Spring MVC routing inside that container.

## 11. Interview questions
1. **Explain the Front Controller pattern as implemented in Spring MVC.**
   * *Answer*: It is implemented via the `DispatcherServlet`. It registers as the single servlet entry point (`/`) in the web container. It intercepts all incoming requests, performs universal operations (like logging, encoding, security checks), and delegates specific execution paths to target controllers.
2. **Where does `DispatcherServlet` get registered?**
   * *Answer*: In Spring Boot, it is auto-registered as a Servlet bean in the embedded servlet container (Tomcat) by the `DispatcherServletAutoConfiguration` class.

## 12. Things to inspect inside this repository
* The console startup logs: Look for lines exposing endpoint mappings under `/actuator` or `/notes` managed by the DispatcherServlet.

## 13. Suggested experiments
* Start the application and make a request with an invalid HTTP method, e.g. `TRACE /notes`. Notice that the response is intercepted and rejected with a `405 Method Not Allowed` by the DispatcherServlet ecosystem before even hitting `NoteController`.

## 14. Next concept to study
[16 - HandlerMapping](16-handler-mapping.md)
