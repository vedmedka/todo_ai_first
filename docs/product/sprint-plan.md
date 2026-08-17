# Sprint-Based Implementation Plan: Quality-First AI Todo App

## Summary

The project is a clean Spring Boot + Angular 21 Todo application with Docker Compose reproducibility, PostgreSQL persistence, TDD, SOLID boundaries, measurable quality gates, and AI Todo generation through mock, OpenAI, Anthropic, and Google providers.

Default startup must work without secrets: `docker compose up --build` runs the app with `AI_PROVIDER=mock`.

## Global Architecture

- `backend/`: Spring Boot REST API, PostgreSQL, Flyway, AI provider adapters, JUnit, JaCoCo, SpotBugs, ArchUnit.
- `frontend/`: Angular 21 app, feature-first structure, Angular ESLint, unit tests, Playwright.
- `docs/`: setup, architecture, AI-provider configuration, sprint plan.
- `scripts/`: full verification, smoke checks, report summaries.
- Backend packages: `common`, `todos`, `todolists`, `ai`, split by `domain`, `application`, `persistence`, `web`, or `provider` where relevant.
- Frontend feature areas: `todos`, `ai`, `shared`.

## Sprint 0: Repository, Docker, Documentation Baseline

- Initialize Git repository with meaningful first commit.
- Create `backend/`, `frontend/`, `docs/`, `scripts/`.
- Add `docker-compose.yml` with `postgres`, `backend`, and `frontend`.
- Add `.env.example` with `AI_PROVIDER=mock`, `OPENAI_API_KEY=`, `ANTHROPIC_API_KEY=`, and `GOOGLE_API_KEY=`.
- Add README quick start, frontend URL, backend health URL, test commands, and provider setup.
- Add `scripts/full-test-sweep.sh` that prints per-suite status and writes suite summaries.

## Sprint 1: Backend Todo Domain And Persistence

- Implement default `Inbox` list and Todo persistence with Flyway.
- Expose default-list Todo CRUD:
  - `GET /api/todo-lists/default/todos`
  - `POST /api/todo-lists/default/todos`
  - `PATCH /api/todo-lists/default/todos/{todoId}`
  - `DELETE /api/todo-lists/default/todos/{todoId}`
- Reject blank Todo titles, trim titles, and support completion/reopen.
- Write failing tests before production code for domain, repository, service, and controller behavior.

## Sprint 2: Backend Quality Gates And API Contracts

- Add JaCoCo line coverage minimum 80% and branch coverage minimum 70%.
- Add SpotBugs with no high or medium findings.
- Add ArchUnit rules for feature-first package boundaries.
- Use a stable API error shape with `code`, `message`, and optional `details`.
- Make `mvn verify` the backend quality command.

## Sprint 3: Frontend Todo Screen

- Build a single German-language `Todos` workspace.
- Visible elements: progress summary, `Manuell` and `KI-Brainstorming` mode switch, manual Todo input, optional due date, `Offen` and `Erledigt` sections.
- Todo row: checkbox, title, optional due date, inline edit, delete icon.
- Manual interactions: add, reject blank title, complete/reopen, edit on title click, save on Enter/blur, cancel on Escape, delete with row-level pending state.
- Cover store/service state, component behavior, and Playwright manual flow.

## Sprint 4: AI Suggestion Contract With Mock Provider

- Implement `POST /api/ai/todo-suggestions`.
- Use in-process `MockTodoSuggestionProvider` as default; no separate AI Docker container.
- AI UI: textarea, `Todos erstellen`, loading state, editable suggestions, checkboxes, `Alle auswählen`, `Ausgewählte übernehmen`, `Verwerfen`.
- AI suggestions are never persisted automatically.
- Preserve prompt text on error.
- Cover backend mock provider, controller behavior, frontend state, and Playwright AI mock flow.

## Sprint 5: OpenAI Provider

- Add `OpenAiTodoSuggestionProvider` behind the shared backend AI interface.
- Select with `AI_PROVIDER=openai` and `OPENAI_API_KEY`.
- Validate/sanitize model output before returning suggestions.
- Automated tests mock the provider client; no real API calls in CI.

## Sprint 6: Anthropic And Google Providers

- Add `AnthropicTodoSuggestionProvider` and `GoogleTodoSuggestionProvider`.
- Select with `AI_PROVIDER=anthropic` or `AI_PROVIDER=google`.
- Support `ANTHROPIC_API_KEY`, `ANTHROPIC_MODEL`, `GOOGLE_API_KEY`, and `GOOGLE_MODEL`.
- Keep provider-specific details out of controllers, Todo services, and Angular.

## Sprint 7: Full Docker Verification, Metrics, README Polish

- `scripts/full-test-sweep.sh` runs backend verify, frontend lint, frontend unit coverage, Playwright e2e, and Docker startup smoke.
- Each suite writes `summary.json` and `output.log`.
- Terminal output shows suite status and coverage/report locations.
- README documents mock, OpenAI, Anthropic, and Google modes.
- GitHub Actions runs the full sweep.

## Sprint 8: Final Review And Commit History Cleanup

- Review commit history, no secrets, complete `.env.example`, German labels, mobile/desktop UI, Docker startup, quality metrics, and full verification.
- Keep mock AI as the default local and test mode.

## Acceptance Criteria

- `docker compose up --build` starts the app with mock AI.
- User can view, add, edit, complete, reopen, and delete Todos.
- User can generate AI suggestions, edit them, select them, and save them.
- OpenAI, Anthropic, and Google providers are selectable through backend config.
- Backend coverage meets 80% line and 70% branch minimums.
- Frontend coverage meets 80% statements, 70% branches, 80% functions, 80% lines.
- Full verification prints human-readable metrics and writes per-suite summaries.
- README is sufficient for a new developer to run the project within 10 minutes.

