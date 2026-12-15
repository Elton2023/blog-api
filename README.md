# BloggerO – Blog REST API

[![CI](https://github.com/Elton2023/blog-api/actions/workflows/ci.yml/badge.svg)](https://github.com/Elton2023/blog-api/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-17-blue)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7-brightgreen)

A backend REST API for a blogging platform. Users register and log in with JWT, then create categories,
write posts and comment on them. Reading is public; writing needs a token. Interactive API docs are served by Swagger UI.

## Tech stack

| Area | Technology |
| --- | --- |
| Language | Java 17 |
| Framework | Spring Boot 2.7 (Web, Data JPA, Security, Validation, Actuator) |
| Auth | Stateless JWT (jjwt), BCrypt password hashing, role-based access (`ROLE_ADMIN`, `ROLE_NORMAL`) |
| Database | MySQL 8 (H2 in tests) |
| API docs | OpenAPI 3 / Swagger UI (springdoc) |
| Testing | JUnit 5, Mockito, MockMvc, Spring Security Test |
| DevOps | Docker, Docker Compose, GitHub Actions |

## Run it

### With Docker (one command)

```bash
git clone https://github.com/Elton2023/blog-api.git
cd blog-api
docker compose up --build
```

This starts MySQL and the API. Then open:

- Swagger UI: http://localhost:8080/swagger-ui.html
- Health check: http://localhost:8080/actuator/health

### Without Docker

Requires Java 17 and a MySQL server on `localhost:3306`.

```bash
./mvnw spring-boot:run
```

Configuration comes from environment variables, with local defaults:

| Variable | Default | Purpose |
| --- | --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/bloggero?createDatabaseIfNotExist=true` | JDBC URL |
| `DB_USERNAME` / `DB_PASSWORD` | `root` / `root` | Database credentials |
| `JWT_SECRET` | dev-only value | Signing key, at least 64 characters. **Set this in any real deployment.** |
| `JWT_VALIDITY_MINUTES` | `300` | Token lifetime |
| `PORT` | `8080` | HTTP port |

### Tests

```bash
./mvnw test
```

Unit tests cover the service layer with Mockito; controller tests use MockMvc with the real security rules;
an integration test runs the full register → login → post → comment flow on an in-memory database.

## Using the API

1. `POST /api/auth/register` with `{"name", "email", "password", "about"}`.
2. `POST /api/auth/login` with `{"username": "<email>", "password"}` to get a token.
3. Send `Authorization: Bearer <token>` on write requests (or click **Authorize** in Swagger UI).

```bash
curl -X POST localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"jane@example.com","password":"secret123"}'
```

## Endpoints

| Method | Endpoint | Description | Auth |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | Register a user | – |
| POST | `/api/auth/login` | Log in, returns a JWT | – |
| GET | `/api/users` · `/api/users/{id}` | List users / get one | – |
| PUT · DELETE | `/api/users/{id}` | Update / delete a user | Admin |
| GET | `/api/categories` · `/api/categories/{id}` | List categories / get one | – |
| POST | `/api/categories` | Create a category | User |
| PUT · DELETE | `/api/categories/{id}` | Update / delete a category | User |
| GET | `/api/posts?pageNumber=0&pageSize=10&sortBy=postId&sortDir=asc` | Paged, sorted list of posts | – |
| GET | `/api/posts/{id}` | Get a post with its comments | – |
| GET | `/api/posts/search?keyword=spring` | Search posts by title | – |
| GET | `/api/users/{id}/posts` · `/api/categories/{id}/posts` | Posts by user / by category (paged) | – |
| POST | `/api/categories/{id}/posts` | Create a post as the logged-in user | User |
| PUT · DELETE | `/api/posts/{id}` | Update / delete a post | User |
| POST | `/api/posts/{id}/comments` | Comment on a post | User |
| DELETE | `/api/comments/{id}` | Delete a comment | User |

Errors come back as JSON with a matching status code: `400` for validation errors (field → message),
`401` without a valid token, `403` without the required role, `404` for missing resources.

## Project structure

```
src/main/java/com/bloggero
├── config/        security, OpenAPI, ModelMapper, role seeding
├── security/      JWT helper, auth filter, user-details adapter
├── controllers/   REST endpoints
├── services/      business logic (interfaces + impl)
├── repositories/  Spring Data JPA repositories
├── entities/      JPA entities: User, Role, Category, Post, Comment
├── payloads/      request/response DTOs
└── exceptions/    custom exceptions and global error handler
```

## Possible next steps

- Restrict editing and deleting posts and comments to their author
- Image upload for posts
- Database migrations with Flyway
