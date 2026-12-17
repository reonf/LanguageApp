# Glossary

Terms introduced while building this project, in plain words. Alphabetical.

**Actuator (Spring Boot):** a module that adds operational endpoints such as `/actuator/health`, which Docker and
hosting platforms call to check whether the app is alive. Only expose what is needed: others can leak internals.

**ADR (Architecture Decision Record):** a short document recording one technical decision: context, options,
choice and consequences. Stored in `docs/adr/`.

**Bundler:** a tool that combines many source files and their imports into a few optimised files the browser
can load. Vite bundles with Rolldown for production builds.

**CI (Continuous Integration):** automatically building and testing every change on a clean machine, so broken
code is caught before it reaches `main`.

**CodeQL:** GitHub's static analysis engine. It turns code into a queryable database and runs security queries
(injection, XSS, ...) against it; findings appear in the repository's Security tab.

**Connection pool:** a set of open database connections the app reuses, because opening one is slow. Spring Boot
uses HikariCP (`HikariPool-1` in the logs).

**Container:** a running, isolated instance of an image. It has its own filesystem and processes but shares
the host's kernel, so it starts in seconds (unlike a full virtual machine).

**Database migration:** a versioned SQL script that changes the schema one step (create a table, add a column).
Applied in order and never edited afterwards, so every database reaches the same state.

**Dependabot:** a GitHub bot that opens pull requests to update outdated dependencies and alerts on known
vulnerabilities (CVEs) in the ones you use.

**Docker Compose:** a tool that starts several containers from one YAML file (`docker-compose.yml`),
including their networks, volumes and environment variables. `docker compose up` starts everything.

**Docker engine (daemon):** the background service that builds images and runs containers. The `docker`
command is only a client that sends requests to it. On Windows it runs inside WSL 2.

**EditorConfig:** a small file (`.editorconfig`) with shared whitespace rules (indentation, line endings)
that most editors apply automatically.

**Execution policy (PowerShell):** a Windows setting that controls whether `.ps1` scripts may run.
`RemoteSigned` allows local scripts and requires downloaded ones to be signed.

**Fast Refresh:** React's hot reloading in development: an edited component is swapped in place without
reloading the page or losing its state. Works only when a file exports nothing but components.

**Flyway:** a migration tool. At startup it applies new `V<n>__<name>.sql` files and records them in the
`flyway_schema_history` table.

**GitHub Actions:** GitHub's automation platform. A _workflow_ (YAML in `.github/workflows/`) contains _jobs_
that run on fresh virtual machines (_runners_); each job is a list of _steps_: shell commands or reusable
_actions_.

**Health check (Docker):** a command Docker runs inside a container to decide whether it is "healthy", not just
running; for PostgreSQL, `pg_isready`.

**Hook (React):** a function starting with `use` (`useState`, `useEffect`, ...) that gives a component state
or side effects. Hooks must be called at the top level of a component, in the same order on every render.

**Image (Docker):** a packaged, read-only template for a container, for example `postgres:18`. Comparable
to a class, where the container is an object.

**JAVA_HOME:** an environment variable pointing to the JDK folder. Build tools and IDEs use it to find Java.

**JDK (Java Development Kit):** the Java compiler, runtime and tools. We use Eclipse Temurin 25 (LTS).

**JPA / Hibernate:** JPA is Java's standard API for mapping objects to tables (an ORM); Hibernate is the
implementation Spring uses. Spring Data JPA generates repository queries on top of it.

**jsdom:** a JavaScript implementation of the browser DOM that runs in Node, so component tests can render
HTML without a real browser.

**JSX / TSX:** HTML-like syntax inside JavaScript/TypeScript (`<h1>Hello</h1>`) that compiles to React
function calls. `.tsx` is a TypeScript file containing JSX.

**Line endings (LF / CRLF):** the invisible characters at the end of each line. Linux and macOS use LF;
Windows traditionally uses CRLF. `.gitattributes` makes Git store LF in the repository.

**LTS (Long-Term Support):** a release line that gets security fixes for years. Preferred for projects
over the newest, short-lived release.

**Maven coordinates (groupId, artifactId, version):** the three values that identify a Java library or project,
e.g. `io.github.reonf:languageapp-backend:0.0.1-SNAPSHOT`. `SNAPSHOT` marks a version still in development.

**Maven Wrapper (`mvnw`):** a small script committed to the repo that downloads the exact Maven version the
project needs, so nobody has to install Maven. `.mvn/wrapper/maven-wrapper.properties` pins the version.

**Maven:** a Java build tool. `pom.xml` declares the project's coordinates, dependencies and plugins; Maven
downloads dependencies to `~/.m2` and runs a fixed lifecycle (`compile`, `test`, `package`, `verify`, ...).

**Monorepo:** one Git repository that contains several projects (here: backend, web, core) that are versioned
and changed together.

**Named volume (Docker):** storage managed by Docker that outlives containers; our database files live in the
`postgres-data` volume. `docker compose down -v` deletes it.

**Node.js:** a JavaScript runtime outside the browser. It runs the frontend tooling (Vite, TypeScript, tests).

**npm:** Node's default package manager. `package.json` lists dependencies (like `pom.xml`), `node_modules/`
holds them, `package-lock.json` pins exact versions.

**OAuth device flow:** a login method for devices without a convenient browser (CLIs, TVs): the device shows a
code, you approve it in a browser, and the device receives an access token.

**PATH:** an environment variable listing the folders the shell searches for commands like `node` or `java`.
Open terminals keep their old copy, so open a new one after installing tools.

**Pinning (to a commit SHA):** referencing an action by its full commit hash instead of a tag. A tag can be moved
to different code; a hash can't, which protects against supply-chain attacks.

**React Testing Library (RTL):** a library for testing components the way a user sees them: find elements by
role or visible text, not by internal implementation details. jest-dom adds matchers like
`toBeInTheDocument()`.

**Repository (Git):** the `.git/` folder holding all commits, branches and history. The files around it are
the **working tree**.

**Required status check:** a CI job that must pass before a pull request can be merged; set in a ruleset.

**Ruleset (GitHub):** repository rules for branches, e.g. "changes to `main` only via pull request, CI must pass,
no force pushes". The newer replacement for branch protection rules.

**Spotless:** a build plugin that applies a code formatter. `spotless:apply` rewrites files, `spotless:check`
fails the build if any file is not formatted. We use it with Palantir Java Format.

**Spring Boot starter:** a dependency that bundles everything for one feature with compatible versions, e.g.
`spring-boot-starter-webmvc` brings Spring MVC, an embedded Tomcat server and Jackson for JSON.

**Supply-chain attack:** compromising software through something it depends on (a library, a build tool, a CI
action) instead of attacking it directly.

**Testcontainers:** a library that starts real services (here PostgreSQL) in throwaway Docker containers for
tests, so tests run against the real database instead of a fake or an in-memory substitute.

**Token scopes:** the permissions an access token carries, for example `repo` (read/write repositories) or
`workflow` (change CI workflow files).

**Type-aware linting:** lint rules that ask the TypeScript compiler for the type of each expression, so they
can catch bugs such as a Promise that is never awaited. Slower than syntax-only rules.

**Vite:** the frontend build tool: a fast development server with hot reloading, plus a production build
that bundles and minifies the app. Vitest reuses its configuration.

**winget:** the Windows package manager, used to install developer tools from the command line.

**WSL 2 (Windows Subsystem for Linux):** a lightweight Linux virtual machine built into Windows. Docker
Desktop runs its engine in it.
