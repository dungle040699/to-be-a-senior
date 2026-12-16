# Project 1: Payment Ledger

> Part of the Senior Engineer Roadmap (see `main`). This branch covers project 1 only.

**Core question:** How do I keep data correct under concurrency?

**Idea:** transfer money between wallets without losing, creating or moving it twice.

**Concepts:** transactions, isolation levels, locking, idempotency, double-entry bookkeeping

**Flow:** request → claim idempotency key → lock accounts → check balance → write debit and credit → commit

**Done when:** 1,000 concurrent transfers leave the total unchanged and no balance negative.

**Design:** requirements, layers, data model and flow are in [docs/design.md](docs/design.md).

## Stack

| Need | Choice | Why |
|---|---|---|
| Language / framework | Java 25, Spring Boot 4.2, Maven | Familiar, so effort goes to the concepts |
| Database | PostgreSQL | Clear isolation levels and row locks; its WAL feeds CDC in project 2 |
| Data access | `JdbcClient`, plain SQL (no JPA) | Every lock and query stays visible |
| Migrations | Flyway | Versioned schema, constraints included |
| Tests | JUnit 5, Testcontainers | Concurrency needs real Postgres, not H2 |
| Load test | k6 | p95/p99 latency, throughput |
| Metrics | Micrometer, Prometheus, Grafana | Latency, connection pool, retries |
| Local setup | Docker Compose | One command to start everything |

Deliberately left out: Redis, Kafka, microservices, Kubernetes. One app and one database are enough for this project.

## Design decisions to make

Record each as an ADR in `docs/adr/` (context, choice, rejected options, consequences).

- [ ] Locking strategy: pessimistic (`SELECT ... FOR UPDATE`), optimistic (version column), or `SERIALIZABLE` with retries
- [ ] Balance: stored column, or derived from ledger entries
- [ ] Money type: `BIGINT` in minor units, or `NUMERIC`
- [ ] Idempotency: where the key is stored, how long it lives, what a replay returns
- [ ] Deadlock avoidance: lock ordering for the two accounts in a transfer

## Milestones

- [ ] Design doc
- [ ] Naive version that shows a lost update
- [ ] Correct concurrency
- [ ] Idempotency
- [ ] Reconciliation and load test

For each milestone: predict → build → break → explain → record the decision.

## Planned layout

```
.
├── README.md
├── docs/
│   ├── design.md
│   ├── adr/
│   └── experiments/      # prediction, result, explanation, fix
├── compose.yaml
├── load-test/
└── app/                  # package dev.seniorpath.ledger
    ├── api               # HTTP
    ├── application       # step order, transaction
    ├── domain            # rules and repository interfaces, plain Java
    └── infrastructure    # SQL
```

Tag the broken versions in git (for example `p1-naive`) so the failures can be replayed.

## Experiments log

| # | Experiment | Prediction | Result |
|---|---|---|---|
| 1 | Two concurrent transfers from the same wallet, default isolation | | |

## How to run

```
cd app && ./mvnw validate    # needs JDK 25
```

There is no application code yet, only the Maven build.

## Next step

Review `docs/design.md` and fill in section 8, your prediction of how the naive version will fail.
