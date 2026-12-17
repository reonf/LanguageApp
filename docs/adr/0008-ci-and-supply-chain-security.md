# 0008. CI with GitHub Actions, supply-chain security and branch protection

- **Status:** Accepted
- **Date:** 2026-12-17

## Context

Every change should be built, linted and tested automatically, and `main` should only receive changes that pass.
Section 6 of the security requirements also asks for dependency updates, vulnerability alerts and code
scanning. The repository is public, so GitHub Actions minutes, Dependabot and CodeQL are free.

## Options considered

**When jobs run**

1. **Always run all jobs:** simple; required checks always report. Docs-only changes still take ~3 minutes.
2. **Path filters per area:** saves minutes, but skipped required checks block merges without extra workarounds.

**How actions are referenced**

1. **Full commit SHA plus a version comment:** immutable; a compromised or moved tag can't change what runs
   (the 2025 `tj-actions/changed-files` attack moved tags to malicious code). Dependabot updates the SHAs.
2. **Major version tags (`@v7`):** readable, but trusts the action owner never to move the tag.

**Security scanning**

1. **Dependabot and CodeQL now.**
2. **Dependabot now, CodeQL in M1.**
3. **Both in M1.**

**Branch protection**

1. **A ruleset requiring CI on `main`.**
2. **No protection:** CI only reports.

## Decision

- **`ci.yml`** runs on every pull request and every push to `main`, with two parallel jobs: `web + core`
  (`npm ci`, lint, format check, typecheck, test, build) and `backend` (`./mvnw -B verify`, including
  Testcontainers). Read-only token, `persist-credentials: false`, outdated PR runs are cancelled.
- **Actions pinned to full commit SHAs.**
- **Dependabot** version updates weekly for npm, Maven, GitHub Actions and the Compose image; minor and patch
  updates grouped. TypeScript, `@types/node` and PostgreSQL major updates are ignored (ADR 0003, Node major,
  PostgreSQL 18). Dependabot security alerts and security updates are enabled in the repository settings.
- **CodeQL** (`codeql.yml`) analyses Java, TypeScript and the workflow files on every pull request, on `main` and
  weekly, without a build (`build-mode: none`).
- **A repository ruleset on `main`:** changes only through pull requests, both CI jobs must pass, linear history,
  no force pushes or deletion. Repository admins can bypass it in an emergency.

## Consequences

- A red CI blocks merging; fixes happen on the branch.
- Dependabot opens pull requests weekly; they go through the same CI and are rebase-merged like other changes.
- The PostgreSQL image in `TestcontainersConfiguration` is not updated by Dependabot; keep it in step with
  `docker-compose.yml` by hand.
- Secret scanning and push protection were already enabled by GitHub for this public repository.
- Dependabot's Maven Wrapper updates regenerate `backend/mvnw.cmd` with CRLF line endings, bypassing
  `.gitattributes`. Before merging such a PR, add a commit to its branch that runs
  `git add --renormalize backend/mvnw.cmd`; don't rebase the branch locally (the CRLF file blocks the rebase), let
  GitHub's rebase merge do it. First seen in PR #7.
