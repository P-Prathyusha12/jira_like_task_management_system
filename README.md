# Jira-Like Task Management System Backend

A robust, enterprise-grade Spring Boot 3 REST API backend that replicates core collaborative functions of project management tools like Jira. 

Developed with a clean, layered architecture (Controller, Service, Repository) and industry best practices.

---

## Technical Stack & Features

* **Framework**: Spring Boot 3.4.x & Spring Data JPA / Hibernate
* **Database**: MySQL 8.x
* **API Documentation**: Swagger UI / OpenAPI 3.0
* **Validation**: Spring Boot Validation Starter (`@Valid`, `@NotBlank`, `@Email`, etc.)
* **Exception Handling**: Centrally controlled with `@RestControllerAdvice`
* **Features Included**:
  * Full User & Project Management
  * Task creation, updates, and assignment
  * Complete auditing logging of all task field updates (`TaskActivity`)
  * Commenting system on tasks with auto-audit logging
  * Dynamic task searching by keyword (on title/description), and filters (project, status, priority, assignee)
  * Server-side pagination and sorting
  * Live project completion progress analytics
  * Overdue task detection
  * Database indexing and constraints for premium performance

---

## Database Configuration

The application is configured to connect to MySQL running on `localhost:3306` with the database name `jira_task_manager`.

### Step 1: Create Database & Seed Sample Data
Open MySQL Workbench or MySQL CLI and execute the SQL scripts in order:
1. Run `src/main/resources/db/schema.sql` to build tables and optimized indexes.
2. Run `src/main/resources/db/data.sql` to populate sample users (Admin, Manager, Developers), sample projects (Apollo, Phoenix), tasks (in different states), comments, and audit trails.

> [!NOTE]
> Database properties such as username and password can be customized inside the configuration file at `src/main/resources/application.properties`.

---

## Import and Setup in Eclipse

Since the project uses standard Maven styling, importing into Eclipse is fast and native:

1. Open Eclipse IDE.
2. Select **File** -> **Import...**
3. Choose **Maven** -> **Existing Maven Projects** and click **Next**.
4. Browse and select the root project directory: `C:\Users\pprat\.gemini\antigravity\scratch\jira-task-manager`
5. Ensure the `pom.xml` is selected and click **Finish**.
6. Eclipse will automatically download all required Maven dependencies.

---

## Running the Application

### Option A: From Eclipse
1. Locate `src/main/java/com/jira/taskmanager/TaskManagerApplication.java` inside the Package Explorer.
2. Right-click the file -> **Run As** -> **Java Application** (or **Spring Boot App** if you have Spring Tools Suite installed).
3. The server will start on port `8080`.

### Option B: From Command Line
If Maven is installed globally on your machine, run:
```bash
mvn spring-boot:run
```

---

## API Testing & Swagger Documentation

Once the backend is running, you can explore, test, and execute REST requests interactively:

* **Interactive Swagger UI**: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
* **OpenAPI Specs (JSON)**: [http://localhost:8080/api-docs](http://localhost:8080/api-docs)

---

## Postman Collection

We have packaged a comprehensive Postman Collection containing ready-to-go test requests for all endpoints!
* **File Location**: `Jira-Like Task Manager.postman_collection.json` (in the project root)
* **Import Instructions**:
  1. Open Postman.
  2. Click **Import** at the top-left.
  3. Drag and drop the `Jira-Like Task Manager.postman_collection.json` file.
  4. Run the requests inside the collection to inspect outputs!
