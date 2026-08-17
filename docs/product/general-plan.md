# Quality-First AI Todo App

## Summary

Build a Docker Compose based Todo application with Spring Boot backend, Angular 21 frontend, PostgreSQL persistence, and AI-assisted Todo generation. The implementation prioritizes clean architecture, TDD, SOLID boundaries, reproducibility, and measurable code quality over feature breadth.

The app starts in mock-AI mode by default so another developer can run it within 10 minutes. Real AI providers are selected through backend configuration: OpenAI, Anthropic, or Google.

## Product And UI

- Main UI is a single Todo workspace with German labels.
- Visible flows: view Todos, add Todo, complete/reopen Todo, edit Todo, delete Todo, and create Todo suggestions through AI brainstorming.
- Todo lists use the compromise model: the backend stores all Todos under a default `Inbox` list, but v1 does not show list management.
- AI suggestions are editable and preselected; the user explicitly accepts selected suggestions before they become real Todos.

## Architecture

- `backend/`: Spring Boot REST API, PostgreSQL, Flyway, AI provider adapters, JUnit, JaCoCo, SpotBugs, and ArchUnit.
- `frontend/`: Angular 21 app, feature-first structure, Angular ESLint, unit tests, and Playwright.
- `docker-compose.yml`: starts PostgreSQL, backend, and frontend.
- AI provider selection is backend-only through `AI_PROVIDER=mock|openai|anthropic|google`.
- `mock` is an in-process backend provider and the default. It needs no API key and no separate Docker container.

## Quality Direction

- Use TDD: failing test, verified failure, minimal implementation, verified pass, then refactor.
- Use SOLID boundaries: controllers map HTTP, services own use cases, repositories own persistence, provider adapters implement one AI application contract.
- Backend coverage target: 80% line, 70% branch.
- Frontend coverage target: 80% statements, 70% branches, 80% functions, 80% lines.
- Full verification must print human-readable suite results and write per-suite `summary.json` files.

