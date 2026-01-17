Purpose
-------
This file gives actionable, repository-specific guidance for AI coding agents (Copilot-style assistants) to be immediately productive in this repository.

Repo status
-----------
- At scan time the repository root contains no source files or configuration (empty workspace). If you see this message, first look for the project's code in sibling folders or branches before making changes here.

What to look for (priority order)
--------------------------------
- `README.md` — top-level project summary and developer commands.
- `package.json`, `yarn.lock` — Node.js projects. Look for `scripts.test` and `scripts.build`.
- `pyproject.toml`, `requirements.txt`, `setup.py` — Python projects. Look for `tool.poetry.scripts`, `pytest` config.
- `pom.xml`, `build.gradle` — Java projects; check `mvn test` / `gradle test` targets.
- `*.sln`, `*.csproj` — .NET projects; use `dotnet build` / `dotnet test`.
- `go.mod` — Go projects; use `go test ./...`.
- `src/`, `pkg/`, `lib/` — typical source folders.
- `tests/`, `spec/` — test suites.
- `.github/workflows/` — CI steps that reveal build/test commands and secrets usage.

Concrete commands (use when corresponding files exist)
---------------------------------------------------
- Node: `npm ci` then `npm test` (or `yarn install && yarn test`) if `package.json` exists.
- Python: create venv and `pip install -r requirements.txt`, then `pytest` when `pytest` or `tests/` present.
- .NET: `dotnet restore && dotnet build && dotnet test` when `*.sln`/`*.csproj` found.
- Java: `mvn -q -DskipTests=false test` or `./gradlew test` depending on files.

Code-change conventions for this repo
-----------------------------------
- Keep changes minimal and focused: one logical change per commit.
- If a `README.md` contains contributor guidelines, follow them. If not present, add a short note in the PR describing local test commands you used.
- Prefer editing files in-place and adding small, test-backed changes. If tests are missing, add a minimal test that demonstrates the change.

Integration and boundaries
-------------------------
- If `Dockerfile`, `docker-compose.yml`, or `.github/workflows` are present, prefer reproducing CI steps locally before changing build logic.
- If the repo uses an external service (look for `.env`, `secrets`, `credentials`), do not hardcode secrets—use mock values and document assumptions.

When unsure
-----------
- Ask for the missing context in the PR description: which language/runtime to assume, how to run locally, and where secrets/config live.
- If files are missing in this repository but referenced by the project README, ask whether to import them or to target a different repository/branch.

If you changed this file
-----------------------
- Keep updates focused: add examples only after verifying the corresponding files exist in the repo.
- When adding a new flavor (new language/build system), include the minimal commands to run tests locally.

Contact
-------
If anything is unclear, leave a short question in the PR and mark the change as WIP; prompt the maintainer to point you to the project root or provide the missing build/test commands.
