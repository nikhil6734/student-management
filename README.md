# Student Management System

A Spring Boot REST API for managing students and their enrolled courses, built for the Enterprise Java lab course. It uses Spring Web MVC, Spring Data JPA with MySQL, Jakarta Validation, Spring Security, and MockMvc tests.

## Tech Stack

- Java 21, Spring Boot 4.1.1, Maven (`mvnw`)
- Spring Web MVC & Jackson
- Spring Data JPA / Hibernate + MySQL (`studentdb`)
- Jakarta Bean Validation (`@Valid`, `@NotBlank`, `@Email`)
- Spring Security (HTTP Basic Auth)
- JUnit 5 & MockMvc

## Low-Level Design

```text
+-------------------------------------------------------------------+
|                        HTTP Client / Postman                      |
+---------------------------------+---------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
| SecurityConfig (SecurityFilterChain)                              |
| - GET /hello -> permitAll()                                       |
| - all other requests -> HTTP Basic Auth (admin / admin123)        |
| - CSRF disabled for REST requests                                 |
+---------------------------------+---------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
| HelloController (@RestController)                                 |
| - /students, /students/{id}, /students/search/*                   |
| - /students/page, /students/sort/name                             |
| - /courses, /students/{studentId}/courses                         |
+-----------------+-------------------------------+-----------------+
                  | @Valid fails                  | valid call
                  v                               v
+---------------------------------+   +-----------------------------+
| GlobalExceptionHandler          |   | Repositories (JpaRepository)|
| (@RestControllerAdvice)         |   | - StudentRepository         |
| - handles validation errors     |   |   findByName, Containing,   |
| - returns 400 {field: message}  |   |   findByEmail               |
+---------------------------------+   | - CourseRepository          |
                                      +--------------+--------------+
                                                     |
                                                     v
+-------------------------------------------------------------------+
| JPA Entities <---> MySQL (studentdb)                              |
| Student [table: students] (1) <-------> (*) Course [table: course]|
|  - id, name, email                           - id, courseName,    |
|  - @OneToMany + @JsonManagedReference          credits            |
|                                              - @ManyToOne +       |
|                                                @JsonBackReference |
+-------------------------------------------------------------------+
```

## Project Structure

```text
student-management/
├── pom.xml
├── mvnw / mvnw.cmd
└── src/
    ├── main/
    │   ├── java/com/example/ucs067/student_management/
    │   │   ├── StudentManagementApplication.java   # Entry point
    │   │   ├── Student.java                        # Student entity + validation
    │   │   ├── Course.java                         # Course entity
    │   │   ├── config/SecurityConfig.java          # HTTP Basic & route rules
    │   │   ├── controller/HelloController.java     # REST endpoints
    │   │   ├── exception/GlobalExceptionHandler.java
    │   │   └── repository/
    │   │       ├── StudentRepository.java
    │   │       └── CourseRepository.java
    │   └── resources/application.properties        # Port, DB & auth config
    └── test/java/com/example/ucs067/student_management/
        └── StudentManagementApplicationTests.java  # MockMvc tests
```

## Implementation Steps

1. Project setup: configured a Maven Spring Boot project (`Java 21`) in `pom.xml` with web, JPA, MySQL, validation, security, and test starters, and set port `8081` and MySQL/security settings in `application.properties`.
2. Entities and relationship: created `Student` (`students` table) and `Course` (`course` table) with `GenerationType.IDENTITY`. Linked them with `@OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)` and `@ManyToOne`, using `@JsonManagedReference` and `@JsonBackReference` to avoid JSON infinite loops.
3. Repositories and queries: extended `JpaRepository` in `StudentRepository` and `CourseRepository`, and added derived methods `findByName`, `findByNameContaining`, and `findByEmail`.
4. REST endpoints: implemented student CRUD (`GET`, `POST`, `PUT`, `DELETE`), search endpoints, pagination (`Pageable`), sorting (`Sort.by("name")`), and course enrollment (`POST /students/{studentId}/courses`) inside `HelloController` using constructor injection and `ResponseEntity`.
5. Validation and error handling: added `@NotBlank` and `@Email` on `Student`, enabled `@Valid` on `POST`/`PUT` bodies, and handled `MethodArgumentNotValidException` in `GlobalExceptionHandler` (`@RestControllerAdvice`) to return a `400 Bad Request` JSON map of field errors.
6. Security: configured `SecurityFilterChain` in `SecurityConfig` to disable CSRF for REST clients, allow `GET /hello` without login, and protect all other routes with HTTP Basic auth (`admin` / `admin123`).
7. Testing: added `StudentManagementApplicationTests` using `@SpringBootTest` and `MockMvc` to test context loading, `/hello`, and validation errors.

## How to Run

### Prerequisites
- JDK 21
- MySQL running on `localhost:3306`

### 1. Create the Database
```sql
CREATE DATABASE IF NOT EXISTS studentdb;
```
Hibernate (`ddl-auto=update`) creates the `students` and `course` tables automatically on startup.

### 2. Check `application.properties`
Update `spring.datasource.username` / `spring.datasource.password` in `src/main/resources/application.properties` if your MySQL credentials differ from `root` / `root`.

### 3. Run the App
```powershell
# Windows
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```
The server starts on `http://localhost:8081`.

### 4. Run Tests
```powershell
.\mvnw.cmd test
```

## API Endpoints

All endpoints except `GET /hello` require HTTP Basic Auth (`admin` / `admin123`).

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/hello` | Public greeting check (`Hello, Spring Boot!`) |
| `GET` | `/student` | Returns a sample `Student` JSON object |
| `GET` | `/students` | Get all students |
| `POST` | `/students` | Create a student (validated) |
| `GET` | `/students/{id}` | Get student by ID (`200` or `404`) |
| `PUT` | `/students/{id}` | Update student name and email |
| `DELETE` | `/students/{id}` | Delete student by ID |
| `GET` | `/students/search/name/{name}` | Find by exact name |
| `GET` | `/students/search/name/contains/{keyword}` | Find by partial name |
| `GET` | `/students/search/email/{email}` | Find by email |
| `GET` | `/students/page` | Paginated list (`?page=0&size=5&sort=name,asc`) |
| `GET` | `/students/sort/name` | Students sorted by name |
| `GET` | `/courses` | Get all courses |
| `POST` | `/students/{studentId}/courses` | Add a course for a student |

Quick test with `curl`:
```bash
curl http://localhost:8081/hello
curl -u admin:admin123 -X POST http://localhost:8081/students -H "Content-Type: application/json" -d '{"name":"Aarav","email":"aarav@example.com"}'
curl -u admin:admin123 -X POST http://localhost:8081/students/1/courses -H "Content-Type: application/json" -d '{"courseName":"Enterprise Java","credits":4}'
```

## Key Concepts and Learning Outcomes

- Building Spring Boot REST APIs with `@RestController`, constructor injection, and `ResponseEntity` status codes (`200`, `400`, `401`, `404`).
- Persisting data in MySQL with Spring Data JPA (`@Entity`, `JpaRepository`), derived query methods, `Pageable`, and `Sort`.
- Modeling `@OneToMany` / `@ManyToOne` relationships with cascading and preventing circular JSON loops using `@JsonManagedReference` and `@JsonBackReference`.
- Validating request bodies with `@Valid` (`@NotBlank`, `@Email`) and returning clean error payloads globally via `@RestControllerAdvice`.
- Securing REST endpoints using `SecurityFilterChain` and HTTP Basic authentication.
- Writing integration tests with `@SpringBootTest` and `MockMvc`.
