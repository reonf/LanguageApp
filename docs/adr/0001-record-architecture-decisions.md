# 0001. Record architecture decisions

- **Status:** Accepted
- **Date:** 2026-12-15

## Context

This project makes many technical decisions (libraries, protocols, data model, security). Months later, the
code shows _what_ was decided but not _why_, or which alternatives were rejected. The project is also a
portfolio piece, so the reasoning behind each decision has to be explainable.

## Options considered

1. **No written record:** decisions live in commit messages, chat history or memory. Cheap, but the
   reasoning gets lost and decisions get re-discussed.
2. **A wiki or external document:** easy to write, but it drifts away from the code and is not versioned
   with it.
3. **Architecture Decision Records (ADRs) in the repository:** short Markdown files, one per decision,
   versioned and reviewed together with the code.

## Decision

We use ADRs, stored in `docs/adr/` as `NNNN-short-title.md`, based on the template in
[0000-template.md](0000-template.md). Each records the context, the options, the decision and the
consequences. ADRs are not rewritten after acceptance; a changed decision gets a new ADR that supersedes
the old one.

## Consequences

- Every significant decision costs a few minutes of writing.
- The history of _why_ the system looks the way it does is kept next to the code and shows up in PRs.
- New contributors (and interviewers) can read the decisions in order.
