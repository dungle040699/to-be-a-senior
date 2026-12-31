# Project guide for Claude

Scope and plan are in `README.md`; read it when the task needs it.

## Goal

A learning project: message queues, async processing, outbox, sagas, then CDC, plus some React.

Longer term I want to grow as a software engineer, not only as a Java Spring Boot developer. Concepts matter more than the language. Time is limited, so keep the scope small.

## How to work with me

- You scaffold, I write the logic. Review my code when I ask.
- Problem-solving practice starts only when I trigger it with `/challenge` (see `.claude/skills/challenge/SKILL.md`). Otherwise answer normally.
- Small steps: create only what the current step needs.
- Ask before committing or pushing.
- Keep answers short and in plain words.
- When we agree on a decision in discussion, record it in this file, so I don't have to explain it again.

## Keeping this file short

- Under 200 lines. It is loaded into every session.
- Only rules and decisions that apply to most tasks, with a brief reason.
- Put long explanations and feature details in `docs/`, and link to them here.
- When adding something, update or remove outdated lines.

## Saving tokens

- Search first, then read only the needed parts of large files.
- Edit in place; don't rewrite or reprint whole files.
- Show only errors and summaries from commands.
- No subagents or web search unless needed or asked.
- Don't re-check what is already known and unlikely to have changed.
- Answer first, briefly. If the request is unclear, ask one short question.

## Quality

- Check the code and the branch before answering about them; don't guess.
- Run tests only when I ask; when run, report the real result, including failures.
- Java code is formatted with Spotless; `.githooks/pre-push` blocks unformatted pushes. Enable once per clone: `git config core.hooksPath .githooks`.
- Say when something is an assumption or was not verified.
- Ask before deleting or overwriting my work, and don't change my code unless asked.
- Check current docs for versions and library behaviour.

## Architecture: DDD and clean architecture

Why: changing a technology should be cheap, and a later rewrite of a service (for example in Go) should keep the same design.

- Changing a tool (database, broker): only its adapter should need rewriting.
- Changing language: the code is rewritten, but design, rules and contracts carry over.
- Changing one service: the others are not affected.

- `domain` is pure code: no framework, database or messaging dependencies.
- Accepted exception, in any language or framework: a tool that only generates boilerplate at build time. Lombok in Java is one (a Java library, not part of Spring Boot).
  - Why: no runtime dependency, and business rules are not tied to a technology.
  - Not covered: tools that need a runtime library or change how the rules behave, such as ORM annotations (`@Entity`).
  - Generated code must not bypass the rules: getters are fine, no setters. Change state through named methods.
- Technology lives in `adapter`. Dependencies point inward: adapter → application → domain.
- Ports (interfaces) only at boundaries.
- Each service is one app (a monolith inside). Services are separate and share no code or tables.
- Contracts between services are language-neutral: plain JSON messages and HTTP, with no Java class names in them.
