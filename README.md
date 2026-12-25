# ShelfWise

A Spring Boot book-tracking and review platform with context-aware spoiler masking, personal bookshelves, dual JWT + session security, role-based author verification, JPQL author analytics, and optional BYOK AI features.

## Features

- **Book Catalog & Search** — Paginated catalog with keyword/genre filtering, soft deletes, and automatic metadata import via the Open Library ISBN API.
- **Personal Bookshelf** — Track books across `TO_READ`, `READING`, and `FINISHED` shelves with status filtering, updates, and removal.
- **Reviews & Spoiler Masking** — 1–5 star reviews where spoiler content is automatically stripped server-side (`masked: true`, `rawNotes` omitted) for viewers who haven't marked the book as `FINISHED`.
- **Dual-Chain Security & RBAC** — Stateless **JWT** authentication for `/api/**` and **Session + CSRF** form login for Thymeleaf web pages, with `RoleHierarchy` (`ADMIN > AUTHOR > USER`) and BCrypt password hashing.
- **Author Verification Queue** — Readers can apply to become verified `AUTHOR`s; `ADMIN`s approve or reject requests transactionally with optimistic locking (`@Version`).
- **Author Analytics** — Real-time JPQL reporting (`COUNT`, `AVG`, `GROUP BY`) for published books, reader status breakdowns, review totals, average ratings, and 1–5 star distributions.
- **BYOK AI Features (Optional)** — Review polishing, automated spoiler detection, and mood-based book recommendations via any OpenAI-compatible API (NVIDIA NIM, OpenRouter, Ollama, OpenAI). Returns a clean `503 Service Unavailable` JSON response when `AI_API_KEY` is not set.
- **Interactive API Docs** — Auto-generated OpenAPI / Swagger UI at `/swagger-ui.html`.

## Tech Stack

- **Language & Framework:** Java 21, Spring Boot, Spring Web, Spring Data JPA, Spring Security, Thymeleaf
- **Database & Migrations:** MySQL 8.4 (Docker Compose), Flyway (`V1__init.sql`)
- **Security & API:** JJWT `0.12.6`, Spring Validation, Springdoc OpenAPI `3.0.0`
- **External Integrations:** Spring `RestClient` (Open Library API & BYOK AI chat completions)
- **Testing:** JUnit 5, Mockito, H2 (test profile)

## Quick Start

### 1. Start MySQL
```bash
# On macOS with Colima (if not already running)
colima start

docker compose up -d
```

### 2. Configure Environment Variables
```bash
cp .env.example .env
```
Update `.env` with your values:

| Variable | Description | Default / Example |
| :--- | :--- | :--- |
| `JWT_SECRET` | Signing secret for JWT tokens (32+ chars) | Required in production |
| `JWT_EXPIRATION_MS` | JWT lifetime in milliseconds | `86400000` (24 hours) |
| `SHELFWISE_ADMIN_USERNAME` | Optional admin bootstrap username | Blank |
| `SHELFWISE_ADMIN_EMAIL` | Optional admin bootstrap email | Blank |
| `SHELFWISE_ADMIN_PASSWORD` | Optional admin bootstrap password | Blank |
| `AI_API_KEY` | Optional API key for AI endpoints | Blank (returns `503` gracefully) |
| `AI_BASE_URL` | OpenAI-compatible base URL | `https://integrate.api.nvidia.com/v1` |
| `AI_MODEL` | Model identifier for AI requests | `nvidia/nemotron-3.5-lightning-30b-a3b` |

### 3. Run the Application

**Option A: Development mode**
```bash
set -a && source .env && set +a
./mvnw spring-boot:run
```

**Option B: Build & run production JAR**
```bash
./mvnw clean package
set -a && source .env && set +a
java -jar target/shelfwise-0.0.1-SNAPSHOT.jar
```

On first startup, Flyway creates all 6 application tables and `DataSeeder` loads 20 approved starter books. Demo readers (`alice` and `bob`) are created only when the `dev` profile is active (`SPRING_PROFILES_ACTIVE=dev`).

## Web Pages & Docs

| Route | Access | Description |
| :--- | :--- | :--- |
| `/books` | Public | Browse, search, filter, and paginate catalog |
| `/books/{id}` | Public | Book details, shelf controls, review form, spoiler-masked reviews |
| `/login`, `/register` | Public | Session-based browser login and registration |
| `/shelf` | Authenticated | Personal bookshelf (`TO_READ`, `READING`, `FINISHED`) |
| `/author/dashboard` | `AUTHOR` / `ADMIN` | Author analytics dashboard |
| `/swagger-ui.html` | Public | Interactive OpenAPI / Swagger UI |

## REST API Overview

- **Auth (`/api/auth`)**
  - `POST /api/auth/register` — Register a new `USER` account and receive a JWT
  - `POST /api/auth/login` — Authenticate and receive a JWT
- **Books (`/api/books`)**
  - `GET /api/books` — List approved books (`keyword`, `genre`, pagination)
  - `GET /api/books/{id}` — Get book details
  - `POST /api/books`, `PUT /api/books/{id}`, `DELETE /api/books/{id}` — Create, update, soft-delete books (authenticated)
- **Personal Shelf (`/api/shelf`)**
  - `GET /api/shelf`, `POST /api/shelf`, `PATCH /api/shelf/{bookId}`, `DELETE /api/shelf/{bookId}` — Manage reading status
- **Reviews (`/api/books/{bookId}/reviews`, `/api/reviews/{id}`)**
  - `GET /api/books/{bookId}/reviews` — List reviews with context-aware spoiler masking
  - `POST /api/books/{bookId}/reviews`, `PUT /api/reviews/{id}`, `DELETE /api/reviews/{id}` — Create, edit, delete reviews
- **AI Features (`/api`)** *(Optional; returns `503` if `AI_API_KEY` is unset)*
  - `POST /api/reviews/{id}/polish` — Polish a review draft
  - `POST /api/reviews/{id}/detect-spoilers` — Check a review for plot spoilers
  - `GET /api/books/recommendations?mood=cozy` — Mood-based catalog recommendations
- **Author Verification & Analytics**
  - `POST /api/author-requests`, `GET /api/author-requests/me` — Submit and view verification requests
  - `GET /api/author/analytics`, `GET /api/author/books/{bookId}/analytics` — Author metrics (`AUTHOR` / `ADMIN`)
- **Admin (`/api/admin`)** *(`ADMIN` only)*
  - `GET /api/admin/books?status=PENDING` — View books awaiting moderation (default `PENDING`)
  - `POST /api/admin/books/import?isbn={isbn}` — Import book metadata from Open Library
  - `GET /api/admin/author-requests`, `PATCH /api/admin/author-requests/{id}` — Review author requests

## Testing & CI

GitHub Actions runs `./mvnw -B test` on pushes to `master` using H2 in-memory test isolation (`src/test/resources/application.properties`), keeping `DataSeeder` out of the test path.

```bash
# Run all tests (7 passing: ShelfwiseApplicationTests, ReviewOwnershipTest, ShelfOwnershipTest, ReviewServiceTest)
./mvnw -B test

# Run spoiler-masking unit tests only
./mvnw test -Dtest=ReviewServiceTest

# Reset local MySQL volume cleanly
docker compose down -v && docker compose up -d
```

## Security & Moderation Notes

- **Authorization errors:** Unauthorized cross-user review mutations return `403 Forbidden` via `GlobalExceptionHandler`; shelf lookups/mutations are scoped to the authenticated user's `(userId, bookId)`.
- **Admin moderation:** Use `GET /api/admin/books?status=PENDING` (default `PENDING`) with approval/rejection endpoints.
- **Environment setup:** Copy `.env.example` to `.env`, set a 32+ character `JWT_SECRET`, and configure `SHELFWISE_ADMIN_*` / optional `AI_*` variables as needed.

## Project Milestones

- `v0.1-milestone-1` — Docker MySQL, Flyway schema, JPA entities, `DataSeeder`
- `v0.2-milestone-2` — Catalog CRUD, Thymeleaf UI, Open Library ISBN import
- `v0.3-milestone-3` — Personal shelf, reviews, spoiler masking, shelf/review UI
- `v0.4-milestone-4` — Dual-chain Spring Security (JWT + Form/CSRF), RBAC, author verification queue
- `v0.5-milestone-5` — JPQL author analytics API & dashboard
- `v0.6-milestone-6` — BYOK AI integration with `503` fallback
- `v0.7-milestone-7` — Unit tests (`ReviewServiceTest`), Swagger/OpenAPI docs, `.env.example`
- `v1.0-milestone-8` — Production JAR packaging & `README.md`
- `v1.0.2` — Ownership hardening (`403` mapping), `ReviewOwnershipTest`, `ShelfOwnershipTest`, `.env.example` cleanup, GitHub Actions CI