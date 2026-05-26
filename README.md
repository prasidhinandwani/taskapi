# Task Management REST API

Spring Boot REST API with JWT authentication, full CRUD, OOP design, exception handling, and JUnit tests.

---

## Stack

| Layer | Tech |
|---|---|
| Framework | Spring Boot 3.2, Java 17 |
| Security | Spring Security + JWT (jjwt 0.11.5) |
| Storage | In-memory ConcurrentHashMap (swap for JPA easily) |
| Validation | Jakarta Bean Validation |
| Tests | JUnit 5 + Mockito + MockMvc |
| Boilerplate | Lombok |

---

## Project Structure

```
src/
├── main/java/com/taskapi/
│   ├── controller/
│   │   ├── AuthController.java       # POST /api/auth/register, /login
│   │   └── TaskController.java       # CRUD /api/tasks
│   ├── service/
│   │   ├── AuthService.java          # Register/login logic
│   │   └── TaskService.java          # Task business logic + ownership checks
│   ├── repository/
│   │   ├── TaskRepository.java       # ConcurrentHashMap store
│   │   └── UserRepository.java       # HashMap store
│   ├── model/
│   │   ├── Task.java                 # Task entity (status/priority enums)
│   │   └── User.java                 # User entity
│   ├── dto/
│   │   ├── TaskDto.java              # CreateRequest, UpdateRequest, Response
│   │   └── AuthDto.java              # LoginRequest, RegisterRequest, TokenResponse
│   ├── security/
│   │   ├── JwtUtils.java             # Token generation & validation
│   │   ├── JwtAuthFilter.java        # Per-request Bearer token filter
│   │   ├── SecurityConfig.java       # HttpSecurity, CORS, stateless sessions
│   │   └── UserDetailsServiceImpl.java
│   └── exception/
│       ├── GlobalExceptionHandler.java    # @RestControllerAdvice
│       ├── TaskNotFoundException.java
│       ├── UserAlreadyExistsException.java
│       └── UnauthorizedAccessException.java
└── test/java/com/taskapi/
    ├── service/
    │   ├── TaskServiceTest.java       # 9 unit tests (Mockito)
    │   └── JwtUtilsTest.java          # 5 JWT unit tests
    └── controller/
        └── TaskControllerTest.java    # 8 MockMvc slice tests
```

---

## Running the App

```bash
# Build
mvn clean package -DskipTests

# Run
mvn spring-boot:run

# Run all tests
mvn test
```

---

## API Reference

### Auth Endpoints (public)

#### Register
```
POST /api/auth/register
Content-Type: application/json

{
  "username": "alice",
  "password": "secret123",
  "email": "alice@example.com"
}
```

#### Login
```
POST /api/auth/login
Content-Type: application/json

{
  "username": "alice",
  "password": "secret123"
}
```

**Both return:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "username": "alice",
  "email": "alice@example.com"
}
```

---

### Task Endpoints (JWT required)

All requests need: `Authorization: Bearer <token>`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/tasks` | Create a task |
| GET | `/api/tasks` | List your tasks |
| GET | `/api/tasks/{id}` | Get one task |
| PUT | `/api/tasks/{id}` | Update a task |
| DELETE | `/api/tasks/{id}` | Delete a task |

#### Create Task
```
POST /api/tasks
Authorization: Bearer <token>

{
  "title": "Buy groceries",
  "description": "Milk, eggs, bread",
  "priority": "HIGH"
}
```

#### Update Task (partial — only include fields you want to change)
```
PUT /api/tasks/1
Authorization: Bearer <token>

{
  "status": "IN_PROGRESS",
  "priority": "LOW"
}
```

**Task statuses:** `TODO` | `IN_PROGRESS` | `DONE`  
**Priorities:** `LOW` | `MEDIUM` | `HIGH`

---

## Error Responses

All errors return a consistent shape:

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Task not found with id: 99",
  "timestamp": "2024-01-15T10:30:00",
  "fieldErrors": null
}
```

Validation errors include `fieldErrors`:
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "fieldErrors": {
    "title": "Title is required",
    "email": "Must be a valid email"
  }
}
```

---

## Design Decisions

**Ownership enforcement** — `TaskService.findAndAuthorize()` checks ownership on every read/write. A user can never touch another user's tasks (403 Forbidden).

**In-memory repository** — `ConcurrentHashMap` for thread safety. To switch to a real DB: add Spring Data JPA, annotate models with `@Entity`, change repos to extend `JpaRepository<T, Long>`.

**Stateless sessions** — JWT is validated on every request via `JwtAuthFilter`. No server-side session state.

**Partial updates** — `PUT /tasks/{id}` uses null-checks so clients only send changed fields.

---

## Extending to a Real DB

1. Add to `pom.xml`: `spring-boot-starter-data-jpa` + your DB driver (H2, PostgreSQL, etc.)
2. Annotate `Task` and `User` with `@Entity`, `@Id`, `@GeneratedValue`
3. Change repositories to `interface TaskRepository extends JpaRepository<Task, Long>`
4. Add `spring.datasource.*` to `application.properties`
