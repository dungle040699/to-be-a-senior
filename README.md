# Senior Engineer Roadmap

Four projects to build senior-level depth. The focus is on concepts, not language.

| # | Project | Core question | Status |
|---|---|---|---|
| 1 | Payment ledger | How do I keep data correct under concurrency? | Not started |
| 2 | CDC streaming pipeline | How do I keep a second copy of data correct? | Not started |
| 3 | Order system with sagas | How do services agree without a shared transaction? | Not started |
| 4 | Mini Redis, then Raft | How are durability and consensus built? | Not started |

## 1. Payment ledger

**Idea:** transfer money between wallets without losing, creating or moving it twice.

**Concepts:** transactions, isolation, locking, idempotency, double-entry

**Flow:** request → claim idempotency key → lock accounts → check balance → write debit and credit → commit

**Milestones**
- [ ] Design doc
- [ ] Naive version that shows a lost update
- [ ] Correct concurrency
- [ ] Idempotency
- [ ] Reconciliation and load test

**Done when:** 1,000 concurrent transfers leave the total unchanged and no balance negative.

## 2. CDC streaming pipeline

**Idea:** stream ledger changes into an analytics store for near-real-time reports.

**Concepts:** ETL, CDC, ordering, offsets, idempotent sinks, windows, replay

**Flow:** ledger database log → CDC connector → broker → stream processor → analytics store → reconciliation

**Milestones**
- [ ] Design doc and batch ETL baseline
- [ ] Snapshot plus live CDC
- [ ] Sink that survives crashes and duplicates
- [ ] Windowed aggregates and late events
- [ ] Schema change, rebuild and lag alerts

**Done when:** target totals match the ledger after random crashes and after a full rebuild.

## 3. Order system with sagas

**Idea:** Order, Inventory and Payment services complete an order together, each owning its data.

**Concepts:** service boundaries, outbox, sagas, compensation, timeouts, tracing

**Flow:** create order → reserve stock → charge wallet → confirm, or release stock and cancel

**Milestones**
- [ ] Modular monolith
- [ ] Split into services and show the dual-write bug
- [ ] Outbox and idempotent consumers
- [ ] Saga with compensation and timeouts
- [ ] Tracing, alerts and a postmortem

**Done when:** every order reaches a correct final state after any one service or the broker fails and recovers.

## 4. Mini Redis, then Raft

**Idea:** build a key-value server, make it durable, then replicate it.

**Concepts:** networking, event loops, append-only logs, fsync, replication, quorum, consensus

**Flow:** client write → leader log → followers acknowledge → majority commit → reply

**Milestones**
- [ ] Server with basic commands
- [ ] Expiry and eviction
- [ ] Crash recovery and snapshots
- [ ] Simple leader/follower replication
- [ ] Raft

**Done when:** a 3-node cluster loses its leader without losing acknowledged writes.

## Working method

For each milestone: predict → build → break → explain → record the decision.

Write a short ADR (context, choice, rejected options, consequences) for each key decision.

## Next step

Write the one-page design doc for Project 1.
