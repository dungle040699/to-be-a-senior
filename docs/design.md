# Payment Ledger: Design

Status: draft, to be reviewed

## 1. Functional requirements

- **FR1:** Transfer money between two wallets
- **FR2:** Reject a transfer with insufficient funds, an invalid amount, the same account twice, or an unknown account
- **FR3:** Retrying with the same idempotency key returns the original result
- **FR4:** Read an account's balance
- **FR5:** Reconciliation reports any balance that differs from its entries

Out of scope: multiple currencies, fees, authentication.

## 2. Non-functional requirements

| ID | Quality | Target | Checked by |
|---|---|---|---|
| NFR1 | Correctness | Entries of each transfer sum to zero; no negative wallet; each key moves money at most once | Concurrency tests, reconciliation |
| NFR2 | Durability | No confirmed transfer is lost when the app or database is killed | `kill -9` during load |
| NFR3 | Performance | p99 under 200 ms at 200 transfers/s across many accounts (first guess, revise after measuring) | k6 |
| NFR4 | Concurrency | 1,000 concurrent transfers finish with no unhandled deadlock | k6, tests |
| NFR5 | Observability | Latency, error rate and connection pool use are visible | Actuator, Grafana |
| NFR6 | Maintainability | `domain` has no Spring or SQL imports | Code review, later an automated test |

When they conflict: correctness first, then durability, then performance.

High availability is out of scope. There is one database, so if it is down, transfers fail safely.

## 3. Layers

```
api → application → domain ← infrastructure
```

| Layer | Contains | May depend on |
|---|---|---|
| `domain` | `Money`, `Account`, `Transfer`, `LedgerEntry`, repository interfaces | Plain Java only |
| `application` | `TransferService`: step order, `@Transactional` | `domain` |
| `infrastructure` | SQL implementations of the repositories | `domain` |
| `api` | Controller, request/response, error mapping | `application`, `domain` |

- Use an interface only where the technology may change (repositories), not for every class.
- Accepted coupling:
  - `@Transactional` in `application`.
  - `findForUpdate` in the repository contract. Correctness depends on row locks, so the contract says so openly.

## 4. API

`POST /transfers`, with an `Idempotency-Key` header:

```json
{ "fromAccountId": 1, "toAccountId": 2, "amount": 500 }
```

`amount` is in minor units (500 = 5.00).

| Status | Meaning |
|---|---|
| 201 | Completed |
| 400 | Invalid amount, or same account twice |
| 404 | Unknown account |
| 409 | Key reused with a different body |
| 422 | Insufficient funds |

A replay with the same key and body returns the original result.

`GET /accounts/{id}` returns the balance.

## 5. Data model

| Table | Columns | Rules |
|---|---|---|
| `account` | id, type (WALLET or SYSTEM), balance BIGINT | `CHECK (type = 'SYSTEM' OR balance >= 0)` |
| `transfer` | id, idempotency_key, request_hash, from_account_id, to_account_id, amount, status, created_at | Key is UNIQUE; `CHECK (amount > 0)` |
| `ledger_entry` | id, transfer_id, account_id, amount (signed), created_at | Append-only |

Money enters through a transfer from the SYSTEM account, which may go negative. The sum of all balances is therefore always zero.

## 6. Transfer flow

One database transaction:

1. Insert the transfer with its idempotency key. If the key exists, return the stored result, or 409 if the body differs.
2. Lock both accounts in ascending id order.
3. Check the balance. If it is too low, store REJECTED and commit, so a replay gets the same answer.
4. Write the debit and credit entries, and update both balances.
5. Set the status to COMPLETED and commit.

A concurrent duplicate waits on the unique key until the first request finishes, so no "in progress" status is needed.

## 7. Proposed decisions

Each one becomes an ADR in `docs/adr/`.

| Decision | Proposal | Main cost |
|---|---|---|
| Locking | Pessimistic row locks | Transfers on a busy account queue up |
| Balance | Stored, and checked against entries | Two things to keep in step |
| Money type | BIGINT minor units | Must be converted for display |
| Idempotency | Unique key on `transfer`, same transaction | Keys live as long as transfers |
| Deadlocks | Always lock in ascending id order | Every code path must follow it |

**Lock mode to settle in the locking ADR:** if `transfer` has foreign keys to `account`, step 1 already takes a `FOR KEY SHARE` lock on both account rows. Two transfers on the same account can then deadlock in step 2 when both ask for `FOR UPDATE`, even with ordered locking. `FOR NO KEY UPDATE` avoids this and still blocks other transfers.

## 8. Prediction

_Fill in before building the naive version._ Two transfers leave the same wallet at the same moment, with no locks, under Postgres's default isolation level:

- What goes wrong?
- Which guarantee breaks?
- Would the `CHECK` constraint catch it?
