# AI Todo App

Docker-first Todo application baseline with three services:

- `postgres`: PostgreSQL 18
- `backend`: Sprint 0 placeholder for the future Spring Boot API
- `frontend`: Sprint 0 placeholder for the future Angular UI

This repository currently implements the startup and verification baseline only. No backend `src` or frontend application code is included yet.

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
   - Backend AI provider info: `http://localhost:8080/api/ai/provider`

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

Run the baseline sweep:

```bash
./scripts/full-test-sweep.sh
```

What it does in Sprint 0:

- validates `docker compose config`
- builds and starts the three-service stack
- checks PostgreSQL readiness
- checks backend health
- checks the frontend homepage

Artifacts are written under `test-results/full-test-sweep/`, including:

- `latest-summary.json`
- `runs/<timestamp>/summary.json`
- `runs/<timestamp>/suites/<suite>/summary.json`
- `runs/<timestamp>/suites/<suite>/output.log`
