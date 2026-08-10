# Architecture Overview

This document provides a high-level overview of the final architecture of the Notes API. By Stage 9, the application has evolved into a clean, modular, and layered architecture that conforms to standard enterprise backend engineering patterns.

---

## The Layered Architecture

```mermaid
graph TD
    Client[Client / Browser] <-->|JSON / HTTP| Controller[Presentation Layer: Controller]
    Controller <-->|DTOs| Service[Business Logic Layer: Service]
    Service <-->|Domain Entities| Repository[Data Access Layer: Repository]
    Repository <-->|Java Objects| Storage[In-Memory Storage]
```

### 1. Presentation Layer (Controller)
* **Location**: `com.notesapi.notesapi.controller`
* **Classes**: `NoteController`
* **Role**: The entry point for external client requests. It handles:
  * HTTP route mappings (GET, POST, PUT, PATCH, DELETE).
  * Serializing/deserializing HTTP payloads (JSON to Java DTOs and vice-versa) using Jackson.
  * Input validation using Spring Validation (`@Valid` JSR-380).
  * Returning proper HTTP status codes and headers.
* **Dependencies**: Injects the `NoteService` bean via constructor injection.

### 2. Business Logic Layer (Service)
* **Location**: `com.notesapi.notesapi.service`
* **Classes**: `NoteService`
* **Role**: The core brain of the application. It handles:
  * Orchestrating business operations.
  * Enforcing business invariants (e.g. capping max page sizes).
  * Managing object mapping between DTOs (`NoteRequest`, `NoteResponse`) and Domain Entities (`Note`).
  * Throwing business-level exceptions (e.g. `NoteNotFoundException`) which are decoupled from HTTP details.
* **Dependencies**: Injects `NoteRepository` and `NoteAppProperties` beans via constructor injection.

### 3. Data Access Layer (Repository)
* **Location**: `com.notesapi.notesapi.repository`
* **Classes**: `NoteRepository`
* **Role**: Abstracting data persistence. It handles:
  * Standard CRUD operations on the data store (`findAll`, `findById`, `save`, `deleteById`).
  * Simulating database primary key generation (using `AtomicLong`).
* **Dependencies**: Manages in-memory storage (`CopyOnWriteArrayList`). Can be swapped with a Spring Data JPA Repository database in the future with zero changes to `NoteService` or `NoteController`!

### 4. Domain Model (Entities)
* **Location**: `com.notesapi.notesapi.model`
* **Classes**: `Note`
* **Role**: Plain Old Java Objects (POJOs) representing the core business resources. Contains state and getter/setter methods.

### 5. Cross-Cutting Concerns
* **Configuration**: `com.notesapi.notesapi.config.NoteAppProperties` binds property configurations from `application.properties` type-safely.
* **Global Exception Handling**: `com.notesapi.notesapi.exception.GlobalExceptionHandler` catches exceptions from any layer and translates them into uniform JSON responses.
* **Logging**: SLF4J / Logback telemetry integrated across all layers.

---

## Design Principles Applied

* **Single Responsibility Principle (SRP)**: Each class has only one reason to change. The controller changes only if routing or API payloads change; the service changes only if business logic changes; the repository changes only if the storage mechanism changes.
* **Separation of Presentation and Domain**: Clients never interact with the database/domain model `Note` directly. By using DTOs, the internal database structure can change without breaking public APIs.
* **Dependency Injection (DI)**: Classes never construct their own dependencies using `new`. Spring manages object lifetimes, making the application loosely coupled, modular, and easy to unit test.
