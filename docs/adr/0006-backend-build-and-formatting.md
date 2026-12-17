# 0006. Backend: Maven, Spring Boot 4.2 and Spotless formatting

- **Status:** Accepted
- **Date:** 2026-12-17

## Context

The `backend` folder needs a Java build tool, a base package, an initial set of Spring Boot starters and a way to
keep the code formatted consistently, as Prettier does for TypeScript. The project brief fixes Java 25 and Spring
Boot; the current stable Spring Boot release is 4.2.0.

## Options considered

**Build tool**

1. **Maven:** declarative `pom.xml`, the most common choice in Spring and enterprise Java, most examples online.
   Verbose; customising the build is harder.
2. **Gradle (Kotlin DSL):** faster incremental builds and a programmable build script. Steeper learning curve;
   build logic can become hard to follow.

**Base package**

1. **`io.github.reonf.languageapp`:** derived from the GitHub account, which is genuinely owned.
2. **`com.languageapp`:** short, but implies owning a domain that isn't owned, and the name is a working title.

**Initial starters**

1. **Minimal (Web MVC + Actuator):** starts without any infrastructure.
2. **Everything for M1 (plus JPA, Flyway, PostgreSQL, Security, Validation):** the app can't start or be tested
   until PostgreSQL runs, and Security locks every endpoint by default.

**Formatting**

1. **Spotless + Palantir Java Format:** formats on `spotless:apply`, fails the build on `spotless:check`;
   Palantir is google-java-format with 4-space indentation and 120-column lines, close to common Spring style.
2. **Spotless + google-java-format:** same mechanism; 2-space indentation, unusual in Spring codebases.
3. **No formatter:** nothing enforced, style drifts.

## Decision

- **Maven**, run through the **Maven Wrapper** (`./mvnw`), so no local Maven installation is needed.
- Base package **`io.github.reonf.languageapp`**, groupId `io.github.reonf`, artifactId `languageapp-backend`.
- Spring Boot **4.2.0** with only **Web MVC and Actuator** for now. JPA, Flyway and PostgreSQL arrive with Docker
  Compose (M0 step 6); Security and Validation in M1. Only the health endpoint is exposed, without details.
- **Spotless with Palantir Java Format**; the `check` goal runs in the `verify` phase, so `./mvnw verify` (and CI)
  fails on unformatted code.

## Consequences

- `./mvnw verify` is the single command that compiles, tests and checks formatting.
- Contributors run `./mvnw spotless:apply` before committing, or the build fails.
- Configuration uses `application.yml`; secrets come from environment variables, never from this file.
- On Java 25 Spotless prints a `sun.misc.Unsafe` deprecation warning; it is harmless and must be fixed upstream.
