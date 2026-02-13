# University Module Registration System

A comprehensive **Spring Boot** application that demonstrates a university module registration system with conflict detection, credit validation, prerequisite checking, waitlist management, and timetable clash prevention.

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [API Documentation](#api-documentation)
- [Database Schema](#database-schema)
- [Architecture & Design Patterns](#architecture--design-patterns)
- [Testing Strategy](#testing-strategy)
- [Docker Support](#docker-support)

---

## Overview

This system manages the end-to-end process of student module registration at a university. It enforces business rules including:

- **Credit limit enforcement** – Students cannot exceed their maximum allowed credits per semester
- **Timetable clash detection** – Prevents registration for modules with overlapping time slots
- **Prerequisite validation** – Ensures students have completed required prerequisite modules
- **Module capacity management** – Tracks enrolment and manages waitlists when modules are full
- **Registration period enforcement** – Only allows registration during designated periods (Early, Normal, Late)

## Features

| Feature | Description |
|---------|-------------|
| 🎓 Student Registration | Register for modules with full validation |
| ⏰ Timetable Management | View timetable, detect time clashes |
| 📋 Waitlist System | Automatic waitlist with FIFO processing |
| ✅ Prerequisite Checking | Validates module prerequisites before registration |
| 💳 Credit Management | Enforces per-semester credit limits |
| 🔒 Registration Periods | Early, Normal, Late, and Closed registration windows |
| 📊 Admin Interface | Module and student management endpoints |
| 📖 API Documentation | Swagger/OpenAPI interactive documentation |
| 🐳 Docker Support | Containerized deployment with MySQL |

## Tech Stack

| Technology | Purpose |
|-----------|---------|
| **Java 17** | Programming language |
| **Spring Boot 3.2.3** | Application framework |
| **Spring Data JPA** | Data access layer |
| **Hibernate** | ORM framework |
| **H2 Database** | In-memory database (development) |
| **MySQL 8.0** | Production database |
| **Lombok** | Boilerplate reduction |
| **SpringDoc OpenAPI** | API documentation |
| **JUnit 5** | Testing framework |
| **Mockito** | Mocking framework |
| **AssertJ** | Fluent assertions |
| **Docker** | Containerization |
| **Maven** | Build tool |

## Project Structure

```
src/
├── main/
│   ├── java/za/ac/university/registration/
│   │   ├── ModuleRegistrationApplication.java
│   │   ├── config/
│   │   │   ├── DatabaseConfig.java
│   │   │   ├── SecurityConfig.java
│   │   │   └── WebConfig.java
│   │   ├── controller/
│   │   │   ├── AdminController.java
│   │   │   ├── ModuleController.java
│   │   │   ├── RegistrationController.java
│   │   │   └── StudentController.java
│   │   ├── dto/
│   │   │   ├── ErrorResponse.java
│   │   │   ├── RegistrationRequest.java
│   │   │   ├── RegistrationResponse.java
│   │   │   ├── TimetableResponse.java
│   │   │   └── ValidationResult.java
│   │   ├── enums/
│   │   │   ├── DayOfWeek.java
│   │   │   ├── ModuleLevel.java
│   │   │   ├── RegistrationPeriod.java
│   │   │   ├── RegistrationStatus.java
│   │   │   └── SessionType.java
│   │   ├── exception/
│   │   │   ├── CreditLimitExceededException.java
│   │   │   ├── GlobalExceptionHandler.java
│   │   │   ├── InvalidRegistrationPeriodException.java
│   │   │   ├── ModuleFullException.java
│   │   │   ├── ModuleNotFoundException.java
│   │   │   ├── PrerequisiteNotMetException.java
│   │   │   ├── RegistrationException.java
│   │   │   ├── StudentNotFoundException.java
│   │   │   └── TimetableClashException.java
│   │   ├── model/
│   │   │   ├── Lecturer.java
│   │   │   ├── Module.java
│   │   │   ├── Prerequisite.java
│   │   │   ├── Registration.java
│   │   │   ├── Student.java
│   │   │   ├── TimeSlot.java
│   │   │   ├── Timetable.java
│   │   │   └── Waitlist.java
│   │   ├── repository/
│   │   │   ├── ModuleRepository.java
│   │   │   ├── RegistrationRepository.java
│   │   │   ├── StudentRepository.java
│   │   │   ├── TimetableRepository.java
│   │   │   └── WaitlistRepository.java
│   │   ├── service/
│   │   │   ├── PrerequisiteService.java
│   │   │   ├── RegistrationService.java
│   │   │   ├── TimetableService.java
│   │   │   ├── ValidationService.java
│   │   │   ├── WaitlistService.java
│   │   │   └── impl/
│   │   │       ├── PrerequisiteServiceImpl.java
│   │   │       ├── RegistrationServiceImpl.java
│   │   │       ├── TimetableServiceImpl.java
│   │   │       ├── ValidationServiceImpl.java
│   │   │       └── WaitlistServiceImpl.java
│   │   ├── util/
│   │   │   ├── DateTimeUtil.java
│   │   │   └── StudentNumberGenerator.java
│   │   └── validator/
│   │       ├── CapacityValidator.java
│   │       ├── CreditLimitValidator.java
│   │       ├── PrerequisiteValidator.java
│   │       ├── RegistrationPeriodValidator.java
│   │       └── TimetableValidator.java
│   └── resources/
│       ├── application.properties
│       ├── application-dev.properties
│       ├── application-prod.properties
│       └── data.sql
├── test/
│   ├── java/za/ac/university/registration/
│   │   ├── controller/
│   │   │   ├── ModuleControllerTest.java
│   │   │   └── RegistrationControllerTest.java
│   │   ├── integration/
│   │   │   └── RegistrationIntegrationTest.java
│   │   ├── repository/
│   │   │   └── RegistrationRepositoryTest.java
│   │   └── service/
│   │       ├── RegistrationServiceTest.java
│   │       ├── TimetableServiceTest.java
│   │       ├── ValidationServiceTest.java
│   │       └── WaitlistServiceTest.java
│   └── resources/
│       └── application-test.properties
├── docker-compose.yml
├── pom.xml
└── README.md
```

## Getting Started

### Prerequisites

- **Java 17** or higher
- **Maven 3.8+**
- **Docker** (optional, for containerized deployment)

### Run Locally (Development)

```bash
# Clone the repository
git clone <repository-url>
cd university-module-registration

# Build the project
mvn clean install

# Run with the dev profile (H2 in-memory database)
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

The application starts at **http://localhost:8080**

### Access Points

| URL | Description |
|-----|-------------|
| http://localhost:8080/swagger-ui.html | Swagger UI API Documentation |
| http://localhost:8080/h2-console | H2 Database Console (dev only) |
| http://localhost:8080/actuator/health | Health Check |

### H2 Console Access (Dev Profile)

- **JDBC URL:** `jdbc:h2:mem:universitydb`
- **Username:** `sa`
- **Password:** `password`

## API Documentation

### Registration Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/v1/registrations` | Register student for a module |
| `GET` | `/api/v1/registrations/validate` | Validate registration before committing |
| `GET` | `/api/v1/registrations/student/{id}` | Get student's registrations |
| `DELETE` | `/api/v1/registrations/{id}` | Cancel a registration |
| `GET` | `/api/v1/registrations/student/{id}/timetable` | Get student timetable |

### Module Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/v1/modules` | List all modules |
| `GET` | `/api/v1/modules/{id}` | Get module by ID |
| `GET` | `/api/v1/modules/code/{code}` | Get module by code |
| `GET` | `/api/v1/modules/level/{level}` | Filter modules by level |
| `GET` | `/api/v1/modules/search?keyword=` | Search modules |
| `GET` | `/api/v1/modules/available` | List available modules |

### Admin Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/v1/admin/modules` | Create a module |
| `PUT` | `/api/v1/admin/modules/{id}` | Update a module |
| `DELETE` | `/api/v1/admin/modules/{id}` | Delete a module |
| `POST` | `/api/v1/admin/students` | Create a student |
| `PUT` | `/api/v1/admin/students/{id}` | Update a student |
| `POST` | `/api/v1/admin/timetable` | Add timetable slot |
| `DELETE` | `/api/v1/admin/timetable/{id}` | Remove timetable slot |

### Sample Registration Request

```json
{
  "studentId": 1,
  "moduleId": 1,
  "semester": 1,
  "year": 2026
}
```

### Sample Registration Response

```json
{
  "registrationId": 1,
  "message": "Successfully registered for COS212 - Data Structures and Algorithms",
  "success": true,
  "waitlisted": false,
  "moduleCode": "COS212",
  "moduleName": "Data Structures and Algorithms",
  "status": "CONFIRMED"
}
```

## Database Schema

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│   students   │     │ registrations│     │   modules    │
├──────────────┤     ├──────────────┤     ├──────────────┤
│ id (PK)      │────>│ student_id   │<────│ id (PK)      │
│ student_no   │     │ module_id    │     │ module_code  │
│ first_name   │     │ status       │     │ module_name  │
│ last_name    │     │ semester     │     │ credits      │
│ email        │     │ year         │     │ level        │
│ level        │     │ reg_date     │     │ max_capacity │
│ max_credits  │     │ final_mark   │     │ enrolment    │
└──────────────┘     └──────────────┘     └──────────────┘
                                                │
      ┌──────────────┐     ┌──────────────┐     │
      │  lecturers   │     │  timetable   │─────┘
      ├──────────────┤     ├──────────────┤
      │ id (PK)      │     │ module_id    │
      │ staff_no     │     │ day_of_week  │
      │ first_name   │     │ start_time   │
      │ last_name    │     │ end_time     │
      │ department   │     │ venue        │
      └──────────────┘     └──────────────┘

      ┌──────────────┐     ┌──────────────┐
      │prerequisites │     │   waitlist   │
      ├──────────────┤     ├──────────────┤
      │ module_id    │     │ student_id   │
      │ required_id  │     │ module_id    │
      │ min_mark     │     │ position     │
      │ corequisite  │     │ is_active    │
      └──────────────┘     └──────────────┘
```

## Architecture & Design Patterns

### Layered Architecture

```
Controller Layer → Service Layer → Repository Layer → Database
       ↓                ↓                ↓
    DTOs          Business Logic    JPA Entities
       ↓                ↓
  Validation      Validators
```

### Design Patterns Used

| Pattern | Implementation |
|---------|---------------|
| **Strategy** | Validators (CreditLimit, Timetable, Prerequisite, Capacity, Period) |
| **Builder** | Lombok `@Builder` for entity and DTO construction |
| **Repository** | Spring Data JPA repositories |
| **Template Method** | Service layer orchestration in RegistrationServiceImpl |
| **Observer** | Waitlist processing triggered on cancellation |
| **Chain of Responsibility** | ValidationServiceImpl chains multiple validators |
| **Factory Method** | `ValidationResult.success()` / `ValidationResult.failure()` |
| **DTO** | Separate request/response objects from entities |

### SOLID Principles

- **S**ingle Responsibility: Each validator handles one concern
- **O**pen/Closed: New validators can be added without modifying existing code
- **L**iskov Substitution: Service interfaces allow interchangeable implementations
- **I**nterface Segregation: Small, focused service interfaces
- **D**ependency Inversion: Controllers depend on service interfaces, not implementations

## Testing Strategy

### Test Categories

| Category | Framework | Description |
|----------|-----------|-------------|
| **Unit Tests** | JUnit 5 + Mockito | Isolated service and validator testing |
| **Controller Tests** | MockMvc | HTTP endpoint testing with mocked services |
| **Repository Tests** | @DataJpaTest | JPA query verification with H2 |
| **Integration Tests** | @SpringBootTest | Full application context end-to-end tests |

### Running Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=RegistrationServiceTest

# Run with verbose output
mvn test -Dsurefire.useFile=false
```

### Test Coverage

- **RegistrationServiceTest** – Registration, cancellation, waitlist scenarios
- **ValidationServiceTest** – Credit limits, timetable clashes, prerequisites, periods
- **TimetableServiceTest** – Timetable generation, clash detection
- **WaitlistServiceTest** – Waitlist add, process, position tracking
- **RegistrationControllerTest** – HTTP status codes, request validation
- **ModuleControllerTest** – Module CRUD endpoints
- **RegistrationRepositoryTest** – Custom JPQL queries
- **RegistrationIntegrationTest** – Full registration lifecycle

## Docker Support

### Run with Docker Compose

```bash
# Build and start all services
docker-compose up --build

# Stop services
docker-compose down

# Stop and remove volumes
docker-compose down -v
```

### Docker Services

| Service | Port | Description |
|---------|------|-------------|
| `app` | 8080 | Spring Boot application |
| `mysql` | 3306 | MySQL 8.0 database |

---

## License

This project is for educational and demonstration purposes.

## Author

Built as a comprehensive demonstration of Spring Boot, JPA, and software engineering best practices.
