# Adventure Book Application

An interactive Choose-Your-Own-Adventure web application built with **Java 21 / Spring Boot** (backend) and **Angular** (frontend). Players can browse, search, filter, import, create, and play interactive branching stories while managing their character's health points and saving their progression.

## Architecture & Project Structure

```text
adventure-book-app/
├── docker-compose.yml                  # Root database/infrastructure orchestration
├── backend/                            # Spring Boot REST API
│   ├── pom.xml                         # Maven dependencies & plugins
│   ├── compose.yaml                    # PostgreSQL database service
│   ├── test-flow.ps1                   # End-to-end API smoke test script
│   └── src/
│       ├── main/java/com/adventure/book/
│       │   ├── config/                 # CORS & OpenAPI/Swagger configuration
│       │   ├── controller/             # REST Controllers (Books, Gameplay, Import, Adventure)
│       │   ├── dto/                    # Java Record DTOs
│       │   ├── exception/              # Domain exceptions & GlobalExceptionHandler
│       │   ├── mapper/                 # Entity <-> DTO mappers
│       │   ├── model/                  # JPA Entities
│       │   ├── repository/             # Spring Data JPA repositories
│       │   ├── security/               # Spring Security configuration
│       │   ├── service/                # Business logic & Gameplay engine
│       │   └── utils/                  # Persistence & structural helpers
│       ├── main/resources/
│       │   ├── application.properties  # Database, Flyway & server settings
│       │   └── db/migration/           # Flyway SQL migrations (V1 to V11)
│       └── test/java/com/adventure/book/
│           └── service/                # JUnit 5 & Mockito unit tests
└── frontend/adventure-book-frontend/   # Angular SPA
    ├── proxy.conf.json                 # Dev proxy forwarding /api to localhost:8080
    └── src/app/
        ├── core/                       # Models, HTTP services, interceptors, validators
        └── features/                   # Home, Book List, Adventure Play, Book Form, Import
```

## Implemented Objectives & Features

1. **Adventure Library (Home & Book List):** Browse all available books, search by title/author, and filter by status, category, or difficulty.
2. **Interactive Gameplay Engine:** Navigate numbered sections (`BEGIN`, `NODE`, `END`) through branching choices.
3. **Consequences & Health System:** Players start each playthrough with **10 Health Points (HP)**. Choices can trigger `LOSE_HEALTH` or `GAIN_HEALTH` consequences. Reaching an `END` section completes the adventure; reaching `0 HP` results in player defeat.
4. **Gameplay Header & UX:** Real-time display of the current book title, remaining HP (with low-health warning), current section number/type, and instant actions (**Save**, **Pause**, **Restart**).
5. **Save & Resume Progression:** Player progress (current section and remaining HP) is persisted on the backend so runs can be paused and resumed seamlessly.
6. **Book Creation & JSON Import:** Create new books through the UI form or upload JSON adventure files via `/api/import/adventure`.
7. **Structural Validation (Frontend & Backend):** Automatically rejects invalid books that violate any rule:
   * Missing or multiple `BEGIN` sections
   * Missing `END` section
   * Non-ending sections without choices
   * Choices referencing non-existent target section IDs

## Prerequisites

* **Java 21+** and **Maven 3.9+** (or Maven Wrapper `./mvnw`)
* **Node.js 20+** and **npm 10+**
* **Docker & Docker Compose** (for PostgreSQL)

## Getting Started

### 1. Start the Database

From the `backend` folder (or root directory):

```bash
cd backend
docker compose up -d
```

### 2. Run the Backend (Spring Boot)

Flyway will automatically apply all database migrations (`V1` through `V11`) on startup:

```bash
cd backend
mvn spring-boot:run
```

* API Base URL: `http://localhost:8080`
* Swagger UI: `http://localhost:8080/swagger-ui.html`

### 3. Run the Frontend (Angular)

In a separate terminal:

```bash
cd frontend/adventure-book-frontend
npm install
npm start
```

* Application URL: `http://localhost:4200` (API requests to `/api` are proxied to `http://localhost:8080`).

## Running Tests & Verification

### Backend Unit Tests (JUnit 5 + Mockito)

```bash
cd backend
mvn test
```

### Frontend Unit Tests (Jasmine + Karma)

```bash
cd frontend/adventure-book-frontend
npm test -- --watch=false
```

### End-to-End API Smoke Test

With the backend running, execute the PowerShell verification script from the `backend` directory:

```powershell
cd backend
.\test-flow.ps1
```