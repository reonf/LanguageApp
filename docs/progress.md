# Progress log

## Session 1 — 2026-12-13

### Done
- Reviewed the project brief and plan.
- Renamed the working title from "Kartenstapel" to **LanguageApp**.
- Checked the dev machine:
  - Installed: Git 2.56 (user.name and user.email set), VS Code, winget.
  - Missing: WSL 2, Node.js LTS, JDK 25 (no `JAVA_HOME`), Docker Desktop, GitHub CLI.
  - VS Code has only C#/.NET extensions; the Java/TS extensions are not installed yet.
  - Maven/Gradle are not needed globally (we'll use the build wrapper).

## Session 2 — 2026-12-14

### Done
- Checked the machine again: nothing new installed since session 1.
- WSL 2 is installed and working (`wsl --status` shows "Default Version: 2"). No Linux distribution is installed; Docker Desktop doesn't need one.

- Session 3 (2026-12-15): Node.js v26.15.0 (LTS) and npm 11.21.3 installed. Fixed the PowerShell "running scripts is disabled" error for `npm` with `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned`.
- Temurin JDK 25.0.5.1 installed; `JAVA_HOME` set by the installer.

- Docker Desktop installed: client and engine 29.10.1, Compose v5.8.1. `docker run hello-world` works. (Docker Desktop needed a sign-out/start before the engine came up.)

- GitHub CLI 2.106.1 installed; logged in as `reonf` (HTTPS, token in the Windows keyring). The first `gh auth login` failed with a transient GitHub `request_failed` error; a retry worked.
- IntelliJ is not installed, so we use VS Code for both Java and TypeScript.

- `git config --global init.defaultBranch main` set.
- VS Code extensions installed: Java pack, Spring Boot pack, ESLint, Prettier, Vitest, Playwright, Container Tools, GitHub Actions, EditorConfig.
- **Machine setup complete.**

### Next
Propose the M0 plan and get Reon's approval before starting.

### Machine setup checklist (done)

Install the tools one at a time, confirming each before moving on:
1. WSL 2 (`wsl --install` in an admin PowerShell, then reboot)
2. Node.js LTS (`winget install OpenJS.NodeJS.LTS`)
3. JDK 25, Temurin (`winget install EclipseAdoptium.Temurin.25.JDK`), then check `JAVA_HOME`
4. Docker Desktop (`winget install Docker.DockerDesktop`)
5. GitHub CLI (`winget install GitHub.cli`, then `gh auth login`)
6. `git config --global init.defaultBranch main`
7. VS Code extensions (list in session 1 chat; depends on the IntelliJ question)

Then propose the step-by-step M0 plan and wait for approval.

### Open questions
