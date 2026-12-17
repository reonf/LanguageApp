# 0004. Develop inside WSL 2 (Ubuntu)

- **Status:** Accepted
- **Date:** 2026-12-17

## Context

The development machine runs Windows 11 with **Smart App Control** enabled. It blocks unsigned native
binaries, and modern JavaScript tooling ships many of them: Vite 8 and Vitest load Rolldown's compiled Rust
binary (`rolldown-binding.win32-x64-msvc.node`), which Windows refused to load ("An Application Control policy
has blocked this file"). Smart App Control could not be turned off on this machine. CI and the future
production servers run Linux.

## Options considered

1. **Turn off Smart App Control:** the simplest fix, but it did not work on this machine, and on many Windows
   versions it cannot be re-enabled without reinstalling Windows.
2. **Workarounds per tool** (for example forcing Rolldown's slower WebAssembly build): fragile; every new
   native tool would break the same way.
3. **Develop inside WSL 2:** the project and all tools (Node via nvm, Temurin JDK via SDKMAN!, Git, GitHub
   CLI) live in Ubuntu 26.04 LTS. VS Code connects through its WSL extension; Docker Desktop shares its engine
   with the distribution.

## Decision

Develop inside **WSL 2 with Ubuntu 26.04 LTS**. The repository lives in the Linux file system
(`~/dev/LanguageApp`), not under `/mnt/c`, because cross-file-system access is slow for `node_modules`.

## Consequences

- Smart App Control does not apply to Linux processes, so native tooling works.
- The local environment matches CI and production (Linux), which reduces "works on my machine" problems.
- File operations in `node_modules` are faster than on NTFS.
- Tools exist twice (Windows and Linux); only the Linux ones are used for this project.
- VS Code must be opened in WSL mode (`code .` from the Ubuntu terminal), with extensions installed on the WSL
  side.
