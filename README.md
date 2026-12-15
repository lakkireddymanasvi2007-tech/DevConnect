# DevConnect — Group B (Spring Boot Lab 01)

## Project Overview

**DevConnect** is a Spring Boot REST API backend for **Group B** built for **Spring Boot Lab 01**. It manages **Developers** and **Projects**, including developer skills, project required skills, project ownership, and project team memberships persisted in **PostgreSQL** via Spring Data JPA and Hibernate.

## Technology Stack

- **Language:** Java 17
- **Framework:** Spring Boot 4.1.2 (Spring Web MVC, Spring Data JPA)
- **ORM:** Hibernate
- **Database:** PostgreSQL
- **Build Tool:** Maven (Maven Wrapper `mvnw` / `mvnw.cmd`)

## Prerequisites

- Java 17 (or newer JDK targeting Java 17)
- PostgreSQL running locally on `localhost:5432`
- Maven or included Maven Wrapper (`./mvnw` or `.\mvnw.cmd`)
- Postman or `curl` / HTTP client for API testing

## Clone and Setup Instructions

```bash
git clone https://github.com/lakkireddymanasvi2007-tech/DevConnect.git
cd DevConnect
```

(Or inside your local `DevConnectGroupB` workspace directory.)

## PostgreSQL Database Setup

Ensure PostgreSQL is running locally on `localhost:5432` with database `devconnectB` and user `devconnect_b`:

```sql
CREATE USER devconnect_b WITH PASSWORD 'your_local_password';
CREATE DATABASE devconnectB OWNER devconnect_b;
GRANT ALL PRIVILEGES ON DATABASE devconnectB TO devconnect_b;
```

On PostgreSQL 15+, also grant schema privileges on `public` inside `devconnectB` if needed:

```sql
\c devconnectB
GRANT ALL ON SCHEMA public TO devconnect_b;
```

## Database Persistence Details

`src/main/resources/application.properties` configures persistent PostgreSQL storage:

- `spring.datasource.url=jdbc:postgresql://localhost:5432/devconnectB`
- `spring.datasource.username=devconnect_b`
- `spring.datasource.password=${DB_PASSWORD}`
- `spring.jpa.hibernate.ddl-auto=update`

Hibernate manages and updates the schema (`developers`, `skills`, `developer_skills`, `projects`, `project_skills`, `project_members`) directly in PostgreSQL. No in-memory database or in-memory map storage is used.

## Environment Variable Configuration

Database credentials are **not** hardcoded in source files or configuration files. Set `DB_PASSWORD` in your local shell before running tests or starting the server:

**PowerShell (Windows):**
```powershell
$env:DB_PASSWORD="your_local_password"
```

**Command Prompt (Windows):**
```cmd
set DB_PASSWORD=your_local_password
```

**macOS / Linux:**
```bash
export DB_PASSWORD="your_local_password"
```

## How to Start the Application

Compile and start with the Maven Wrapper:

```powershell
$env:DB_PASSWORD="your_local_password"
.\mvnw.cmd clean compile test-compile
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

If port `8080` is occupied locally (for example, by a local PostgreSQL service), start Spring Boot on port **8081** without changing `application.properties`:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
```

---

## API Endpoints

### Health Endpoints

| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `GET` | `/health` | Basic liveness check | `200 OK` |
| `GET` | `/api/v1/status` | Service status and timestamp JSON | `200 OK` |

### Developer Endpoints (`/api/v1/developers`)

| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/developers` | Create a new developer | `201 Created`, `400 Bad Request`, `409 Conflict` |
| `GET` | `/api/v1/developers` | Get all developers | `200 OK`, `204 No Content` |
| `GET` | `/api/v1/developers/{id}` | Get a developer by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/developers/{id}` | Full update/replacement of a developer | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of a developer | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/developers/search?skill={skill}` | Search distinct developers by skill name (case-insensitive) | `200 OK`, `204 No Content`, `400 Bad Request` |

### Project Endpoints (`/api/v1/projects`)

| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/projects` | Create a new project | `201 Created`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/projects` | Get all projects | `200 OK`, `204 No Content` |
| `GET` | `/api/v1/projects/{id}` | Get a project by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/projects/{id}` | Full update/replacement of a project | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update of a project | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/projects/search?skill={skill}` | Search distinct projects by skill name (case-insensitive) | `200 OK`, `204 No Content`, `400 Bad Request` |
| `GET` | `/api/v1/projects/developer/{developerId}` | Get distinct projects where developer is owner or member | `200 OK`, `204 No Content`, `404 Not Found` |

---

## DTO Reference

### Developer Request DTOs

- **`CreateDeveloperRequestDTO`** (`POST /api/v1/developers`)
- **`UpdateDeveloperRequestDTO`** (`PUT /api/v1/developers/{id}`)
- **`PatchDeveloperRequestDTO`** (`PATCH /api/v1/developers/{id}`)

| Field | Type | Required (POST / PUT) | Description |
| :--- | :--- | :--- | :--- |
| `name` | `String` | Yes | Developer full name |
| `email` | `String` | Yes | Unique developer email address |
| `phoneNumber` | `String` | Yes | Unique phone number |
| `bio` | `String` | Yes | Developer biography |
| `city` | `String` | No | City of residence |
| `yearsOfExperience` | `Double` | No | Years of experience (`0` to `60`) |
| `gitHubUrl` | `String` | No | Unique GitHub profile URL (also accepts `githubUrl` JSON alias) |
| `linkedInUrl` | `String` | No | Unique LinkedIn profile URL (also accepts `linkedinUrl` JSON alias) |
| `skills` | `List<String>` | No | Skill names (resolved case-insensitively or created in `skills`) |

### Developer Response DTO (`DeveloperResponseDTO`)

| Field | Type | Description |
| :--- | :--- | :--- |
| `id` | `Long` | Server-generated developer ID |
| `name` | `String` | Developer name |
| `email` | `String` | Developer email |
| `phoneNumber` | `String` | Developer phone number |
| `bio` | `String` | Developer biography |
| `city` | `String` | Developer city |
| `yearsOfExperience` | `Double` | Years of experience |
| `githubUrl` | `String` | GitHub URL |
| `linkedinUrl` | `String` | LinkedIn URL |
| `skills` | `List<String>` | Sorted unique skill names |
| `createdAt` | `LocalDateTime` | Server-managed creation timestamp (preserved on updates) |
| `updatedAt` | `LocalDateTime` | Server-managed last-update timestamp |

### Project Request DTOs

- **`CreateProjectRequestDTO`** (`POST /api/v1/projects`)
- **`UpdateProjectRequestDTO`** (`PUT /api/v1/projects/{id}`)
- **`PatchProjectRequestDTO`** (`PATCH /api/v1/projects/{id}`)

| Field | Type | Required (POST / PUT) | Description |
| :--- | :--- | :--- | :--- |
| `title` | `String` | Yes | Project title |
| `description` | `String` | Yes | Project description |
| `status` | `ProjectStatus` | Yes | `OPEN`, `IN_PROGRESS`, `COMPLETED`, or `CANCELLED` |
| `ownerId` | `Long` | Yes | Existing developer ID who owns the project |
| `skills` | `List<String>` | No | Required/associated skill names |
| `members` | `List<ProjectMemberRequestDTO>` | No | Project members (`{ "developerId": Long, "memberRole": MemberRole }`; `memberRole` defaults to `CONTRIBUTOR`; valid roles: `OWNER`, `ADMIN`, `MENTOR`, `CONTRIBUTOR`) |

### Project Response DTO (`ProjectResponseDTO`)

| Field | Type | Description |
| :--- | :--- | :--- |
| `projectId` | `Long` | Server-generated project ID |
| `title` | `String` | Project title |
| `description` | `String` | Project description |
| `status` | `ProjectStatus` | Project status enum |
| `ownerId` | `Long` | Owner developer ID |
| `ownerName` | `String` | Owner developer name |
| `skills` | `List<String>` | Sorted unique project skill names |
| `members` | `List<ProjectMemberSummaryDTO>` | Bounded member summaries (`developerId`, `developerName`, `memberRole`, `joinedAt`) |
| `createdAt` | `LocalDateTime` | Server-managed creation timestamp (preserved on updates) |
| `updatedAt` | `LocalDateTime` | Server-managed last-update timestamp |

---

## PUT and PATCH Behavior & Explicit Null-Handling Rules

### PUT Behavior
- Performs a **full replacement** of all client-managed fields on the existing record.
- All required client-managed fields must be supplied (`name`, `email`, `phoneNumber`, `bio` for Developer; `title`, `description`, `status`, `ownerId` for Project).
- Omitted optional fields (`city`, `gitHubUrl`, `linkedInUrl`, `yearsOfExperience`, `skills`, `members`) are cleared/replaced (`null` for optional scalars, empty list for collections).
- Existing entity ID (`id` / `projectId`) and server-managed `createdAt` are preserved; no new record is created.

### PATCH Behavior & Explicit Null Handling
Both `PatchDeveloperRequestDTO` and `PatchProjectRequestDTO` track field presence in JSON setters:

1. **Omitted fields** are not modified and preserve their existing database values.
2. **Optional scalar fields** (`city`, `gitHubUrl`, `linkedInUrl`, `yearsOfExperience` on Developer): sending an explicit `null` clears the field to `null` (blank strings for optional string fields are also normalized to `null`).
3. **Required non-nullable fields** (`name`, `email`, `phoneNumber`, `bio` on Developer; `title`, `description`, `status`, `ownerId` on Project): sending an explicit `null` or blank string returns `400 Bad Request`.
4. **Collection fields** (`skills`, `members`): omitting the field leaves existing associations untouched; sending `[]` clears all associations; sending explicit `null` returns `400 Bad Request`.
5. **Server-managed fields** (`id`/`projectId`, `createdAt`, `updatedAt`): clients cannot set or overwrite IDs or `createdAt`.

---

## Example Requests and Responses

### Create Developer (`POST /api/v1/developers`)

Request:
```json
{
  "name": "Alice Sharma",
  "email": "alice.sharma@example.com",
  "phoneNumber": "9876543210",
  "bio": "Backend Java and Spring Boot engineer",
  "city": "Bengaluru",
  "yearsOfExperience": 3.5,
  "gitHubUrl": "https://github.com/alicesharma",
  "linkedInUrl": "https://linkedin.com/in/alicesharma",
  "skills": ["Java", "Spring Boot", "PostgreSQL"]
}
```

Response (`201 Created`):
```json
{
  "id": 1,
  "name": "Alice Sharma",
  "email": "alice.sharma@example.com",
  "phoneNumber": "9876543210",
  "bio": "Backend Java and Spring Boot engineer",
  "city": "Bengaluru",
  "yearsOfExperience": 3.5,
  "githubUrl": "https://github.com/alicesharma",
  "linkedinUrl": "https://linkedin.com/in/alicesharma",
  "skills": ["Java", "PostgreSQL", "Spring Boot"],
  "createdAt": "2026-12-15T21:45:00.123456",
  "updatedAt": "2026-12-15T21:45:00.123456"
}
```

### Create Project (`POST /api/v1/projects`)

Request:
```json
{
  "title": "DevConnect API",
  "description": "Developer collaboration backend built with Spring Boot and PostgreSQL",
  "status": "IN_PROGRESS",
  "ownerId": 1,
  "skills": ["Java", "Spring Boot", "PostgreSQL"],
  "members": [
    { "developerId": 1, "memberRole": "OWNER" },
    { "developerId": 2, "memberRole": "CONTRIBUTOR" }
  ]
}
```

Response (`201 Created`):
```json
{
  "projectId": 1,
  "title": "DevConnect API",
  "description": "Developer collaboration backend built with Spring Boot and PostgreSQL",
  "status": "IN_PROGRESS",
  "ownerId": 1,
  "ownerName": "Alice Sharma",
  "skills": ["Java", "PostgreSQL", "Spring Boot"],
  "members": [
    {
      "developerId": 1,
      "developerName": "Alice Sharma",
      "memberRole": "OWNER",
      "joinedAt": "2026-12-15T21:46:00.123456"
    },
    {
      "developerId": 2,
      "developerName": "Bob Verma",
      "memberRole": "CONTRIBUTOR",
      "joinedAt": "2026-12-15T21:46:00.123456"
    }
  ],
  "createdAt": "2026-12-15T21:46:00.123456",
  "updatedAt": "2026-12-15T21:46:00.123456"
}
```

---

## Postman Collection Usage

1. Import `DevConnectGroupB.postman_collection.json` into Postman.
2. The collection uses `baseUrl = http://localhost:8081` by default (matching the local port `8081` run command). Update `baseUrl` if you run on `8080`.
3. Run the **Developers** folder requests in order (create developers, duplicate email/phone `409`, list, get by ID, unknown ID `404`, `PUT`, `PATCH` single/multi/explicit null, matching & non-matching skill search).
4. Run the **Projects** folder requests in order (create project, unknown owner `404`, duplicate member `409`, list, get by ID, unknown ID `404`, `PUT`, `PATCH` single/multi, matching & non-matching skill search, projects by developer ID, unknown developer ID `404`).
5. Restart the Spring Boot application and re-run `GET /api/v1/developers` and `GET /api/v1/projects` to verify PostgreSQL persistence across restarts.

---

## Verification Checks Actually Performed

- `.\mvnw.cmd clean compile test-compile`: **PASSED** (28 main source files and 1 test source file compiled cleanly).
- `.\mvnw.cmd test`: **FAILED** (`DevConnectApplicationTests.contextLoads` threw `org.postgresql.util.PSQLException: FATAL: password authentication failed for user "devconnect_b"` because `DB_PASSWORD` is not set in the current environment).
- **Remaining / Blocked Verification Work**:
  - `.\mvnw.cmd test`, application startup on port `8081`, live API testing of all Developer and Project endpoints, and PostgreSQL restart-persistence verification could not be executed in this session because the `DB_PASSWORD` environment variable for `devconnect_b` is not set in the Windows Process, User, or Machine environment.
