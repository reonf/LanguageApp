# Glossary

Terms introduced while building this project, in plain words. Alphabetical.

**ADR (Architecture Decision Record):** a short document recording one technical decision: context, options,
choice and consequences. Stored in `docs/adr/`.

**Bundler:** a tool that combines many source files and their imports into a few optimised files the browser
can load. Vite bundles with Rolldown for production builds.

**Container:** a running, isolated instance of an image. It has its own filesystem and processes but shares
the host's kernel, so it starts in seconds (unlike a full virtual machine).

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

**Hook (React):** a function starting with `use` (`useState`, `useEffect`, ...) that gives a component state
or side effects. Hooks must be called at the top level of a component, in the same order on every render.

**Image (Docker):** a packaged, read-only template for a container, for example `postgres:18`. Comparable
to a class, where the container is an object.

**JAVA_HOME:** an environment variable pointing to the JDK folder. Build tools and IDEs use it to find Java.

**JDK (Java Development Kit):** the Java compiler, runtime and tools. We use Eclipse Temurin 25 (LTS).

**jsdom:** a JavaScript implementation of the browser DOM that runs in Node, so component tests can render
HTML without a real browser.

**JSX / TSX:** HTML-like syntax inside JavaScript/TypeScript (`<h1>Hello</h1>`) that compiles to React
function calls. `.tsx` is a TypeScript file containing JSX.

**Line endings (LF / CRLF):** the invisible characters at the end of each line. Linux and macOS use LF;
Windows traditionally uses CRLF. `.gitattributes` makes Git store LF in the repository.

**LTS (Long-Term Support):** a release line that gets security fixes for years. Preferred for projects
over the newest, short-lived release.

**Monorepo:** one Git repository that contains several projects (here: backend, web, core) that are versioned
and changed together.

**Node.js:** a JavaScript runtime outside the browser. It runs the frontend tooling (Vite, TypeScript, tests).

**npm:** Node's default package manager. `package.json` lists dependencies (like `pom.xml`), `node_modules/`
holds them, `package-lock.json` pins exact versions.

**OAuth device flow:** a login method for devices without a convenient browser (CLIs, TVs): the device shows a
code, you approve it in a browser, and the device receives an access token.

**PATH:** an environment variable listing the folders the shell searches for commands like `node` or `java`.
Open terminals keep their old copy, so open a new one after installing tools.

**React Testing Library (RTL):** a library for testing components the way a user sees them: find elements by
role or visible text, not by internal implementation details. jest-dom adds matchers like
`toBeInTheDocument()`.

**Repository (Git):** the `.git/` folder holding all commits, branches and history. The files around it are
the **working tree**.

**Token scopes:** the permissions an access token carries, for example `repo` (read/write repositories) or
`workflow` (change CI workflow files).

**Type-aware linting:** lint rules that ask the TypeScript compiler for the type of each expression, so they
can catch bugs such as a Promise that is never awaited. Slower than syntax-only rules.

**Vite:** the frontend build tool: a fast development server with hot reloading, plus a production build
that bundles and minifies the app. Vitest reuses its configuration.

**winget:** the Windows package manager, used to install developer tools from the command line.

**WSL 2 (Windows Subsystem for Linux):** a lightweight Linux virtual machine built into Windows. Docker
Desktop runs its engine in it.
