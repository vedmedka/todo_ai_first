# AI Todo App

Docker-first Todo application with a Spring Boot backend, Angular 21 frontend, PostgreSQL persistence, and AI-assisted Todo planning.

## Quick Start

Prerequisite: Docker with Docker Compose.

```bash
docker compose up --build
```

Open the frontend at `http://localhost:4200`. The backend health endpoint is `http://localhost:8080/actuator/health`.

The default AI mode is `mock`, so the app starts without API keys.

## AI Provider Modes

```bash
AI_PROVIDER=mock docker compose up --build
AI_PROVIDER=openai OPENAI_API_KEY=... docker compose up --build
AI_PROVIDER=anthropic ANTHROPIC_API_KEY=... docker compose up --build
AI_PROVIDER=google GOOGLE_API_KEY=... docker compose up --build
```

Provider switching is backend-only. The Angular frontend always calls the Spring Boot API.

## Verification

```bash
./scripts/full-test-sweep.sh
```

The sweep prints suite results and writes artifacts under `test-results/full-sweep/`.

