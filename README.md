# Task Manager API

Small REST API for managing tasks. The project was built as a practical Java/Spring Boot backend exercise: layered architecture, CRUD operations, validation, database persistence, HTTP error handling and integration tests.

## Tech stack

- Java 21
- Spring Boot
- Spring Web MVC
- Spring Data JPA
- H2 in-memory database
- SQL schema and seed data
- Maven
- JUnit 5 / AssertJ

## Features

- Create, read, update and delete tasks
- Filter tasks by status
- Filter tasks by priority
- Search tasks by title
- Sort tasks by selected fields
- Paginate task lists
- Validate incoming requests
- Return clear HTTP responses for validation errors and missing tasks
- Store tasks in an H2 database
- Create the database schema from SQL
- Load sample data from SQL
- Test main API flows

## Task model

```json
{
  "id": 1,
  "title": "Prepare internship application",
  "description": "Add README and tests",
  "status": "IN_PROGRESS",
  "priority": "HIGH",
  "dueDate": "2026-07-01",
  "createdAt": "2026-05-25T16:00:00",
  "updatedAt": "2026-05-25T16:00:00"
}
```

Available statuses:

- `TODO`
- `IN_PROGRESS`
- `DONE`

Available priorities:

- `LOW`
- `MEDIUM`
- `HIGH`

## Running locally

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

The API is available at:

```text
http://localhost:8080/api/tasks
```

The H2 console is available at:

```text
http://localhost:8080/h2-console
```

H2 JDBC URL:

```text
jdbc:h2:mem:taskmanager
```

## SQL

The database schema is created from:

```text
src/main/resources/schema.sql
```

Sample data is loaded from:

```text
src/main/resources/data.sql
```

Example SQL queries for the H2 console:

```sql
SELECT * FROM tasks;
```

```sql
SELECT *
FROM tasks
WHERE status = 'TODO';
```

```sql
SELECT *
FROM tasks
WHERE priority = 'HIGH'
ORDER BY due_date ASC;
```

```sql
SELECT *
FROM tasks
WHERE LOWER(title) LIKE '%spring%'
ORDER BY due_date ASC;
```

## Example requests

Create a task:

```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Prepare internship application","description":"Add README and tests","status":"IN_PROGRESS","priority":"HIGH","dueDate":"2026-07-01"}'
```

Get all tasks:

```bash
curl http://localhost:8080/api/tasks
```

The list endpoint returns a paginated response:

```json
{
  "content": [],
  "page": 0,
  "size": 10,
  "totalElements": 0,
  "totalPages": 0,
  "first": true,
  "last": true
}
```

Filter by status:

```bash
curl "http://localhost:8080/api/tasks?status=TODO"
```

Filter by priority:

```bash
curl "http://localhost:8080/api/tasks?priority=HIGH"
```

Search by title:

```bash
curl "http://localhost:8080/api/tasks?title=spring"
```

Sort tasks:

```bash
curl "http://localhost:8080/api/tasks?sortBy=title&direction=desc"
```

Paginate tasks:

```bash
curl "http://localhost:8080/api/tasks?page=0&size=5"
```

Combine filters and sorting:

```bash
curl "http://localhost:8080/api/tasks?status=TODO&priority=HIGH&title=java&sortBy=dueDate&direction=asc&page=0&size=5"
```

Supported sorting fields:

- `id`
- `title`
- `status`
- `priority`
- `dueDate`
- `createdAt`
- `updatedAt`

Invalid query parameters return `400 Bad Request` with validation details:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Task query validation failed",
  "path": "/api/tasks",
  "validationErrors": {
    "sortBy": "Allowed values: [createdAt, dueDate, id, priority, status, title, updatedAt]"
  }
}
```

Update a task:

```bash
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"Finish task manager API","description":"Add validation and tests","status":"DONE","priority":"MEDIUM","dueDate":"2026-07-01"}'
```

Delete a task:

```bash
curl -X DELETE http://localhost:8080/api/tasks/1
```

## Running tests

```bash
./mvnw test
```

On Windows:

```powershell
.\mvnw.cmd test
```
