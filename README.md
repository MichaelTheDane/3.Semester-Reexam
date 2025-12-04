
# Reexam – Item Booking API

*By: Michael Schönemann-Paul*

## How to run, test, and use the app

### 1. Prerequisites

- Java 17+
- Maven
- Docker running (for Testcontainers-based tests)
- Local PostgreSQL running for **dev** (non-test) mode  
  - A database matching your `DB_NAME` in `config.properties`
  - `config.properties` (in `src/main/resources`) with:
  ```properties
    DB_NAME=appdb
    DB_USERNAME=postgres
    DB_PASSWORD=postgres
    ```

---

### 2. Run the application

Rightclick on `Main` and click `Run Main.main()`

* The app starts on **[http://localhost:7070](http://localhost:7070)**
* Root page: `GET /` → renders `index.html`
* REST API base: `http://localhost:7070`
---
### 3. Run the tests

From project root:

```bash
mvn test
```

This will:

* Start a Testcontainers Postgres instance (using `HibernateConfig` test settings)
* Start a Javalin server on a test port
* Run integration tests with Rest Assured against all REST endpoints

You should see `BUILD SUCCESS` and all tests passing when everything is wired correctly.

---

### 4. Quick “do something” workflow


Open [api-test.http](api-test.http) and follow each step in it.

---

## User Stories – What was implemented
*rewritten and summarized using **ChatGPT***

### US-1: Database & JPA entities

* Defined `Student` and `Item` JPA entities with a one-to-many relationship.
* Added `ItemCategory` enum for item types (VIDEO, VR, SOUND, PRINT, TOOL).
* Configured Hibernate via `HibernateConfig` and created `DataPopulator` to seed sample students and items.

### US-2: DAOs & DTOs

* Introduced DTO layer (`ItemDTO`, `StudentDTO`) for all API input/output.
* Implemented generic `IDAO<T,ID>` and concrete `ItemDAO`/`StudentDAO` using JPA/Hibernate.
* Added methods to assign/unassign items to/from students while keeping both sides of the relationship consistent.

### US-3: REST endpoints

* Added Javalin controllers for `Item` and `Student` resources.
* Implemented CRUD endpoints for items and students plus borrowing management:

    * `/items`, `/items/{id}`, `/items/{itemId}/students/{studentId}`, `/items/populate`
    * `/students`, `/students/{id}`
* All endpoints use DTOs and return JSON.

### US-4: Filtering & summaries

* Extended `GET /items` to support filtering by category via query param: `GET /items?category=VIDEO`.
* Implemented summary endpoint `GET /students/summary` to return total purchase price and item count per student.

### US-5: External shop integration

* Added `ShopDTO` and `ShopService` to consume `https://shopapi.cphbusinessapps.dk/shops` and `/shops/category/{category}`.
* Enriched `GET /items/{id}` so each item includes a list of relevant shops for its category.
* Exposed `GET /shops/category/{category}` to list shops for any category.

### US-6: Automated testing

* Created `ApiIntegrationTest` using JUnit 5 and Rest Assured.
* Bootstraps a Javalin test server and Testcontainers-based Postgres.
* Tests cover all REST endpoints and verify inclusion of student/borrowing data and shop data where applicable.

### US-7: JWT auth & role-based authorization

* Implemented `/login` returning a JWT token for user `admin/admin` with role `ADMIN`.
* Added `AuthService` to generate/verify tokens and to enforce admin role.
* Protected all modifying endpoints (POST/PUT/DELETE + assign/populate) to require a valid admin token; unauthorized access returns `401 Unauthorized`.

---

## How data objects are handled
*rewritten and summarized using **ChatGPT***

The project makes a clear distinction between **entities**, **DTOs**, and **external data**:

* **Entities (`app.entities`)**

    * `Student`, `Item`, `ItemCategory`
    * Represent the database model and are annotated with JPA/Hibernate annotations.
    * Used **only** in the persistence layer (DAOs, `DataPopulator`).

* **DTOs (`app.dto`)**

    * `ItemDTO`, `StudentDTO`, `StudentSummaryDTO`, `ShopDTO`, `LoginRequestDTO`
    * Represent the data exposed to and received from the API.
    * Controllers parse request bodies into DTOs and return DTOs as JSON responses.
    * DTOs may contain extra computed/aggregated fields (e.g. `ItemDTO.borrowerId`, `ItemDTO.shops`, `StudentDTO.borrowedItemIds`, `StudentSummaryDTO.totalPurchasePrice`).

* **Mapping between entities and DTOs**

    * Performed inside DAOs (`ItemDAO`, `StudentDAO`) and, for summary data, in `StudentDAO` using JPQL aggregates.
    * DAOs convert `Item`↔`ItemDTO`, `Student`↔`StudentDTO` and ensure relationship fields (borrower, borrowedItems) are correctly reflected via IDs in DTOs.

* **External data (Shop API & JWT claims)**

    * Shop data from the external API is mapped into `ShopDTO` and then attached to `ItemDTO` for `GET /items/{id}`.
    * JWT payload is not exposed as entities; instead, `AuthService` reads the token claims (e.g. `role`) and enforces access rules.

This separation keeps persistence concerns, API contracts, and external integration cleanly decoupled.

---

## Component overview & why we use them
*rewritten and summarized using **ChatGPT***

* **Entities (`app.entities`)**

    * *What:* JPA/Hibernate-annotated classes (`Student`, `Item`, `ItemCategory`).
    * *Why:* Represent database tables and relationships; used by ORM to persist and query data.

* **DTOs (`app.dto`)**

    * *What:* Simple data-transfer objects for items, students, summaries, shops, and login requests.
    * *Why:* Define the API contract; prevent direct exposure of entity internals and allow shaping responses (IDs, aggregates, extra fields).

* **DAOs (`app.persistence`)**

    * *What:* `IDAO<T, ID>`, `ItemDAO`, `StudentDAO`.
    * *Why:* Encapsulate persistence logic (CRUD, queries, borrowing operations) and entity↔DTO mapping, keeping services and controllers persistence-agnostic.

* **Services (`app.services`)**

    * *What:* `ItemService`, `StudentService`, `ShopService`, `AuthService`.
    * *Why:* Contain business logic: orchestrate DAOs, call external APIs, compute summaries, enforce auth; provide a clean API for controllers.

* **Controllers (`app.controllers`)**

    * *What:* `ItemController`, `StudentController`, `ShopController`, `AuthController`.
    * *Why:* Define REST endpoints, parse inputs into DTOs, call services, and return HTTP responses; the main interface between HTTP and the domain.

* **Configuration (`app.config`)**

    * *What:* `HibernateConfig`, `DataPopulator`, plus existing `SessionConfig`, `ThymeleafConfig`.
    * *Why:* Configure Hibernate (dev & test modes), bootstrap the EntityManagerFactory, seed sample data, configure Javalin session handling and template engine.

* **Persistence utilities (`app.persistence.ConnectionPool`)**

    * *What:* A HikariCP-based connection pool for plain JDBC usage.
    * *Why:* Available if raw SQL is ever needed; currently the main persistence uses JPA/Hibernate, but the pool can be reused for direct JDBC operations.

* **External integration (Shop API)**

    * *What:* `ShopService` + `ShopDTO`.
    * *Why:* Fetches shop data from `shopapi.cphbusinessapps.dk` and enriches item responses and category-based shop listings.

* **Authentication & Authorization (`AuthService`, `/login`)**

    * *What:* JWT generation/verification and role check; `AuthController` for `/login`.
    * *Why:* Ensure only authenticated admin users can perform modifying operations (create/update/delete/assign/populate), returning `401` when unauthorized.

* **Web framework (Javalin & Thymeleaf)**

    * *What:* `app.Main` sets up Javalin, JSON mapper, static file serving, and Thymeleaf rendering.
    * *Why:* Javalin provides a lightweight HTTP server and routing for REST endpoints; Thymeleaf supports server-side rendered views (e.g. `index.html`).

* **Tests (`src/test/java/app/ApiIntegrationTest.java`)**

    * *What:* JUnit + Rest Assured integration tests.
    * *Why:* Automatically verify all REST endpoints, data inclusion (students, shops), and behavior across user stories, catching regressions early.

