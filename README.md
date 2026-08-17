# AI Todo App

Docker-first Todo application with three services:

- `postgres`: PostgreSQL 18
- `backend`: Spring Boot REST API
- `frontend`: Angular 21 UI

The app lets users manage Todos manually and generate editable Todo suggestions from free text through AI. Mock AI is the default mode, so the project runs without secrets.

## Quick Start

Prerequisite: Docker Desktop or Docker Engine with Compose v2.

1. Optionally copy `.env.example` to `.env` and adjust values.
2. Start the stack:

```bash
docker compose up --build
```

3. Open:
   - Frontend: `http://localhost:4200`
   - Backend health: `http://localhost:8080/actuator/health`
   - Backend health: `http://localhost:8080/actuator/health`

The default AI mode is `mock`, so `docker compose up --build` works without API keys and without any separate AI container.

## Environment

Supported backend provider settings:

```bash
AI_PROVIDER=mock
OPENAI_API_KEY=
OPENAI_MODEL=gpt-4.1-mini
ANTHROPIC_API_KEY=
ANTHROPIC_MODEL=claude-3-5-haiku-latest
GOOGLE_API_KEY=
GOOGLE_MODEL=gemini-1.5-flash
POSTGRES_DB=todo
POSTGRES_USER=todo
POSTGRES_PASSWORD=todo
```

Provider switching remains backend-only:

```bash
AI_PROVIDER=mock docker compose up --build
AI_PROVIDER=openai OPENAI_API_KEY=... docker compose up --build
AI_PROVIDER=anthropic ANTHROPIC_API_KEY=... docker compose up --build
AI_PROVIDER=google GOOGLE_API_KEY=... docker compose up --build
```

## Verification

Run the full sweep:

```bash
./scripts/full-test-sweep.sh
```

What it does:

- validates `docker compose config`
- runs backend `mvn verify`
- runs frontend lint
- runs frontend unit coverage
- builds and starts the three-service stack
- checks PostgreSQL readiness
- checks backend health
- checks the frontend homepage
- runs Playwright e2e against the started app

Quality gates:

- Backend coverage minimums: 80% line, 70% branch.
- Backend static checks: ArchUnit package rules and SpotBugs medium-or-higher findings.
- Frontend coverage minimums: 80% statements, 70% branches, 80% functions, 80% lines.

Artifacts are written under `test-results/full-test-sweep/`, including:

- `latest-summary.json`
- `runs/<timestamp>/summary.json`
- `runs/<timestamp>/suites/<suite>/summary.json`
- `runs/<timestamp>/suites/<suite>/output.log`

## API

- `GET /api/todo-lists/default/todos`
- `POST /api/todo-lists/default/todos`
- `PATCH /api/todo-lists/default/todos/{todoId}`
- `DELETE /api/todo-lists/default/todos/{todoId}`
- `POST /api/ai/todo-suggestions`

Todos are stored under an internal default `Inbox` list. The UI intentionally does not expose list management in v1.

## Project Structure

- `backend/`: Spring Boot API, Flyway migrations, Todo and AI provider packages.
- `frontend/`: Angular 21 Todo workspace and Playwright tests.
- `docs/product/`: general plan and sprint implementation plan.
- `scripts/full-test-sweep.sh`: Docker-first verification workflow.
