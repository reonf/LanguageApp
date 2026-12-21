# Glossary

Terms introduced while building this project, in plain words. Alphabetical.

**Access token:** a short-lived token (here: 1 hour) the app sends with each API request
(`Authorization: Bearer ...`). For Auth0 it is a JWT the backend can verify without calling Auth0.

**Actuator (Spring Boot):** a module that adds operational endpoints such as `/actuator/health`, which Docker and
hosting platforms call to check whether the app is alive. Only expose what is needed: others can leak internals.

**ADR (Architecture Decision Record):** a short document recording one technical decision: context, options,
choice and consequences. Stored in `docs/adr/`.

**Audience (`aud`):** the token claim naming which API a token is meant for. Our backend rejects tokens whose
audience isn't `https://api.languageapp`, so a token for another API can't be replayed against ours.

**Auth0:** a hosted identity provider (owned by Okta). It runs registration, login, password reset and attack
protection, and issues tokens for our app.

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

**CORS (Cross-Origin Resource Sharing):** browser rules for when a page from one origin (e.g. our web app) may
read responses from another (our API). The API names the allowed origins; the browser asks first with a
"preflight" `OPTIONS` request. CORS protects users' browsers, not the API: curl ignores it.

**CSP (Content-Security-Policy):** a response header telling the browser which scripts, styles and frames a
page may load. It limits the damage of XSS. Our API sends the strictest policy because it serves only JSON.

**CSRF (Cross-Site Request Forgery):** another website makes the user's browser send a request to our API, and
the browser attaches the user's cookies automatically. Our API authenticates with a bearer token in the
`Authorization` header, which browsers never attach on their own, so Spring's CSRF protection is switched off.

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

**HTTPS tunnel (ngrok):** a service that gives a local dev server a public HTTPS address, so a phone can reach
`localhost:5173`. We use ngrok's free fixed dev domain for iPhone testing.

**Identity provider (IdP):** a service that authenticates users and tells other applications who they are, via
standard protocols such as OpenID Connect.

**IDOR / BOLA (Broken Object-Level Authorization):** accessing someone else's data by changing an ID in a
request (`/cards/123` → `/cards/124`). The top risk in the OWASP API Security Top 10.

**Image (Docker):** a packaged, read-only template for a container, for example `postgres:18`. Comparable
to a class, where the container is an object.

**JAVA_HOME:** an environment variable pointing to the JDK folder. Build tools and IDEs use it to find Java.

**JDK (Java Development Kit):** the Java compiler, runtime and tools. We use Eclipse Temurin 25 (LTS).

**JIT (just-in-time) provisioning:** creating our own user record the first time a user calls the API with a
valid token, instead of during a separate registration step in our backend.

**JPA / Hibernate:** JPA is Java's standard API for mapping objects to tables (an ORM); Hibernate is the
implementation Spring uses. Spring Data JPA generates repository queries on top of it.

**jsdom:** a JavaScript implementation of the browser DOM that runs in Node, so component tests can render
HTML without a real browser.

**JSX / TSX:** HTML-like syntax inside JavaScript/TypeScript (`<h1>Hello</h1>`) that compiles to React
function calls. `.tsx` is a TypeScript file containing JSX.

**JWKS (JSON Web Key Set):** the public keys an identity provider publishes at a well-known URL. Our backend
uses them to check that a token was really signed by Auth0.

**JWT `alg: none`:** an unsigned token whose header claims "no algorithm". Some old libraries accepted it as valid,
which let anyone forge tokens. Our decoder only accepts RS256, and a test proves `none` is rejected.

**JWT (JSON Web Token):** a signed, base64-encoded JSON document with claims such as `sub` (who), `aud` (for
which API) and `exp` (until when). Anyone can read it; only the key holder can sign it.

**Line endings (LF / CRLF):** the invisible characters at the end of each line. Linux and macOS use LF;
Windows traditionally uses CRLF. `.gitattributes` makes Git store LF in the repository.

**LTS (Long-Term Support):** a release line that gets security fixes for years. Preferred for projects
over the newest, short-lived release.

**Maven:** a Java build tool. `pom.xml` declares the project's coordinates, dependencies and plugins; Maven
downloads dependencies to `~/.m2` and runs a fixed lifecycle (`compile`, `test`, `package`, `verify`, ...).

**Maven coordinates (groupId, artifactId, version):** the three values that identify a Java library or project,
e.g. `io.github.reonf:languageapp-backend:0.0.1-SNAPSHOT`. `SNAPSHOT` marks a version still in development.

**Maven Wrapper (`mvnw`):** a small script committed to the repo that downloads the exact Maven version the
project needs, so nobody has to install Maven. `.mvn/wrapper/maven-wrapper.properties` pins the version.

**Mermaid:** a text format for diagrams inside Markdown (` ```mermaid `). GitHub renders it as a picture, so
diagrams live in Git and are reviewed like code.

**Monorepo:** one Git repository that contains several projects (here: backend, web, core) that are versioned
and changed together.

**Named volume (Docker):** storage managed by Docker that outlives containers; our database files live in the
`postgres-data` volume. `docker compose down -v` deletes it.

**Node.js:** a JavaScript runtime outside the browser. It runs the frontend tooling (Vite, TypeScript, tests).

**npm:** Node's default package manager. `package.json` lists dependencies (like `pom.xml`), `node_modules/`
holds them, `package-lock.json` pins exact versions.

**OAuth 2.0 / OpenID Connect (OIDC):** OAuth 2.0 is the standard for getting access tokens to call an API; OIDC
adds a standard way to log users in and learn who they are. Auth0 implements both.

**OAuth device flow:** a login method for devices without a convenient browser (CLIs, TVs): the device shows a
code, you approve it in a browser, and the device receives an access token.

**OpenAPI:** a standard, machine-readable description of an HTTP API (paths, parameters, request and response
shapes). Ours is generated from the Spring controllers (code-first) and committed as the contract; the TypeScript
types are generated from it, so client and server cannot drift apart unnoticed.

**PATH:** an environment variable listing the folders the shell searches for commands like `node` or `java`.
Open terminals keep their old copy, so open a new one after installing tools.

**Pinning (to a commit SHA):** referencing an action by its full commit hash instead of a tag. A tag can be moved
to different code; a hash can't, which protects against supply-chain attacks.

**PKCE (Proof Key for Code Exchange):** an addition to the OAuth login redirect that stops a stolen
authorization code from being exchanged for tokens. Required for browser and mobile apps.

**Problem Details (RFC 9457):** the standard JSON format for HTTP API errors (`type`, `title`, `status`,
`detail`), sent as `application/problem+json`.

**Race condition:** a bug where the result depends on the timing of two things running at once. Example: phone
and laptop both make their first request, both see "no user yet", both insert. We avoid it with an
`INSERT ... ON CONFLICT DO NOTHING` plus a unique column, so the database decides who wins.

**Rate limiting / token bucket:** capping how many requests a caller may make. A token bucket holds up to N
tokens, refills steadily, and each request takes one; an empty bucket means 429 Too Many Requests.

**React Testing Library (RTL):** a library for testing components the way a user sees them: find elements by
role or visible text, not by internal implementation details. jest-dom adds matchers like
`toBeInTheDocument()`.

**Refresh token rotation:** each refresh token can be used once and is replaced by a new one. If an old one is
used again (a sign of theft), the whole chain is revoked.

**Repository (Git):** the `.git/` folder holding all commits, branches and history. The files around it are
the **working tree**.

**Required status check:** a CI job that must pass before a pull request can be merged; set in a ruleset.

**Resource server:** in OAuth terms, the API that receives access tokens and checks them. Our Spring Boot backend
is one.

**Ruleset (GitHub):** repository rules for branches, e.g. "changes to `main` only via pull request, CI must pass,
no force pushes". The newer replacement for branch protection rules.

**Secure context:** a page served over HTTPS (or from `localhost`). Browsers only enable sensitive APIs there, such
as the Web Crypto API that PKCE needs and service workers.

**Spotless:** a build plugin that applies a code formatter. `spotless:apply` rewrites files, `spotless:check`
fails the build if any file is not formatted. We use it with Palantir Java Format.

**Spring Boot starter:** a dependency that bundles everything for one feature with compatible versions, e.g.
`spring-boot-starter-webmvc` brings Spring MVC, an embedded Tomcat server and Jackson for JSON.

**SSO session (Auth0):** Auth0's own login cookie. While it is valid, "Log in" returns immediately without
showing the login page; logging out of the app also ends it.

**STRIDE:** a threat-modelling checklist: Spoofing, Tampering, Repudiation, Information disclosure, Denial of
service, Elevation of privilege. Applied to each trust boundary.

**Supply-chain attack:** compromising software through something it depends on (a library, a build tool, a CI
action) instead of attacking it directly.

**Testcontainers:** a library that starts real services (here PostgreSQL) in throwaway Docker containers for
tests, so tests run against the real database instead of a fake or an in-memory substitute.

**Threat model:** a document answering: what are we building, what can go wrong, what are we doing about it,
and did we do a good job. Ours is `docs/security/threat-model.md`.

**Token scopes:** the permissions an access token carries, for example `repo` (read/write repositories) or
`workflow` (change CI workflow files).

**Trust boundary:** a line where data passes between parts with different levels of trust, e.g. browser → API.
Everything crossing it must be checked on the receiving side.

**Type-aware linting:** lint rules that ask the TypeScript compiler for the type of each expression, so they
can catch bugs such as a Promise that is never awaited. Slower than syntax-only rules.

**Universal Login:** Auth0's hosted login and sign-up page. The app redirects there instead of showing its own
password form, so passwords never touch our code.

**Vite:** the frontend build tool: a fast development server with hot reloading, plus a production build
that bundles and minifies the app. Vitest reuses its configuration.

**Web app manifest:** a JSON file (`manifest.webmanifest`) describing an installable web app: name, start URL,
icons, and `display: standalone`, which opens it without the browser's address bar.

**winget:** the Windows package manager, used to install developer tools from the command line.

**WSL 2 (Windows Subsystem for Linux):** a lightweight Linux virtual machine built into Windows. Docker
Desktop runs its engine in it.
