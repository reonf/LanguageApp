# Glossary

Terms introduced while building this project, in plain words. Alphabetical.

**ADR (Architecture Decision Record):** a short document recording one technical decision: context, options,
choice and consequences. Stored in `docs/adr/`.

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

**Image (Docker):** a packaged, read-only template for a container, for example `postgres:18`. Comparable
to a class, where the container is an object.

**JAVA_HOME:** an environment variable pointing to the JDK folder. Build tools and IDEs use it to find Java.

**JDK (Java Development Kit):** the Java compiler, runtime and tools. We use Eclipse Temurin 25 (LTS).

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

**Repository (Git):** the `.git/` folder holding all commits, branches and history. The files around it are
the **working tree**.

**Token scopes:** the permissions an access token carries, for example `repo` (read/write repositories) or
`workflow` (change CI workflow files).

**winget:** the Windows package manager, used to install developer tools from the command line.

**WSL 2 (Windows Subsystem for Linux):** a lightweight Linux virtual machine built into Windows. Docker
Desktop runs its engine in it.
