# Task Manager API

A Spring Boot REST API for task and team collaboration, built as a **study project** to practice Spring MVC architecture, JWT authentication, and relational data modeling. Not intended for production use.

## Features

- **Authentication** — JWT-based register/login/logout with a server-side token blacklist
- **User management** — view and update profile
- **Teams** — create teams, add members with roles (`ADMIN` / `MEMBER`)
- **Tasks** — create, read, update, delete, assign, filter by status, search by title
- **Collaboration** — comments and attachments (metadata only) on tasks

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 22 |
| Framework | Spring Boot 3.3.4 (Spring MVC, Spring Security) |
| ORM | Spring Data JPA / Hibernate |
| Database | MySQL 8 |
| Auth | JWT (JJWT 0.12.6) |
| Build Tool | Maven |
| Boilerplate | Lombok |

## Entity Model

```
User ─┬──1:N──> Team (createdBy)
      ├──N:M──> Team (via TeamMembership, with role: ADMIN/MEMBER)
      └──1:N──> Task (as assignee)

Team ──1:N──> Task   (every task belongs to exactly one team)

Task ──1:N──> Comment
Task ──1:N──> Attachment (fileUrl/fileName metadata only — no file upload)
```

## Getting Started

### Prerequisites
- Java 22
- Maven
- MySQL 8 running locally

### Setup
1. Clone the repo
   ```bash
   git clone <your-repo-url>
   cd task-manager
   ```
2. Update DB credentials in `src/main/resources/application.yml` if needed (defaults to `root`/`root`, database auto-created on first run).
3. Run the app
   ```bash
   mvn spring-boot:run
   ```
4. API available at `http://localhost:8080`

## API Overview

All endpoints except `/api/auth/register` and `/api/auth/login` require a JWT:
```
Authorization: Bearer <token>
```

### Auth
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Log in, returns JWT |
| POST | `/api/auth/logout` | Invalidate current token |

### Users
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/users/me` | Get current user's profile |
| PUT | `/api/users/me` | Update current user's profile |

### Teams
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/teams` | Create a team (creator becomes ADMIN) |
| GET | `/api/teams` | List teams the user belongs to |
| POST | `/api/teams/{teamId}/members` | Add a member (ADMIN only) |

### Tasks
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/tasks` | Create a task |
| GET | `/api/tasks?teamId=&status=&search=` | List/filter/search tasks by team |
| GET | `/api/tasks/my-tasks` | Tasks assigned to the current user |
| GET | `/api/tasks/{id}` | Get a single task |
| PUT | `/api/tasks/{id}` | Update a task (incl. reassign) |
| PATCH | `/api/tasks/{id}/status?status=` | Update task status |
| DELETE | `/api/tasks/{id}` | Delete a task (ADMIN only) |

### Comments & Attachments
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/tasks/{taskId}/comments` | Add a comment |
| GET | `/api/tasks/{taskId}/comments` | List comments |
| POST | `/api/tasks/{taskId}/attachments` | Add attachment metadata |
| GET | `/api/tasks/{taskId}/attachments` | List attachments |

## Project Structure

```
src/main/java/com/taskmanager/
├── entity/       JPA entities
├── repository/   Spring Data repositories
├── security/     JWT util, filter, blacklist, user details service
├── config/       Spring Security config
├── dto/          Request/response DTOs, grouped by feature
├── service/      Business logic
├── controller/   REST controllers
└── exception/    Global exception handling
```

## Known Limitations

This is a study project, so a few things are intentionally simplified:
- Token blacklist is **in-memory** (resets on app restart)
- No refresh token — access token expires after 24h with no renewal
- Attachments store file URLs/metadata only, not actual file uploads
- Task search matches title only, not description
- No pagination on list endpoints

## License

For educational use only.
