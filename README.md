# Project 3: Order System with Sagas

> Part of the Senior Engineer Roadmap (see `main`). This branch covers project 3 only.

**Core question:** How do services agree without a shared transaction?

**Idea:** a small online shop selling limited-stock gadgets in flash sales, paid from a prepaid wallet. You never pay for something you don't get, and the shop never sells something it doesn't have.

**Concepts:** message queues, asynchronous processing, outbox, idempotent consumers, sagas, compensation, timeouts, and CDC (after the first week)

**Flow:** create order → reserve stock → charge wallet → confirm, or release stock and cancel

**Done when:** every order reaches a correct final state after any one service or the broker fails, once the failed part recovers.

Status: planned, no code yet.

## Business rules

1. One order is for one product, quantity one.
2. Stock is reserved before the wallet is charged.
3. If payment fails, the reserved stock is released.
4. An order not finished within 1 minute is cancelled, and anything reserved or charged is undone. This includes a stock reservation or payment that happens late.
5. Clicking "Buy" twice creates one order.

## Order states

```
PENDING → CONFIRMED
PENDING → CANCELLING → CANCELLED
```

`CANCELLING` means a refund or stock release may still be in progress. An order becomes `CANCELLED` only when everything has been undone.

## Message rules

- A message can arrive twice: handle it once.
- A reply can arrive late: if the order is no longer `PENDING`, don't continue it, and undo what the step did.
- Messages can arrive out of order: if "release stock" comes before its "reserve stock", Inventory records the release and ignores the later reserve.
- Apply the same rule to "refund" and "charge" in Payment.

## Architecture

```
web (React) → order-service ⇄ RabbitMQ ⇄ inventory-service
                                       ⇄ payment-service

order-service ── HTTP ──► inventory-service   (products)
order-service ── HTTP ──► payment-service     (balance)
```

| Component | Job |
|---|---|
| `web` | One page: products, "Buy", balance, order status |
| `order-service` | Takes orders, orchestrates the saga, serves the front end |
| `inventory-service` | Reserves and releases stock |
| `payment-service` | Charges and refunds the wallet |
| PostgreSQL | One instance, with a separate schema and user per service |
| RabbitMQ | Commands and replies between services |

Each service owns its data: no reading or joining another service's tables. The front end reads products and balance through `order-service`, over HTTP.

Inside `order-service`, one app with these modules: `order`, `messaging`, `outbox`, `saga`.

## Stack

| Need | Choice | Why |
|---|---|---|
| Services | Java 25, Spring Boot, Maven | Familiar, so effort goes to the concepts |
| Database | PostgreSQL | Local transactions for state plus outbox |
| Broker | RabbitMQ | Acknowledgements, retries and dead-letter queues are easy to see |
| Saga style | Orchestration | The whole flow is visible in one place |
| Outbox publisher | Polling | Every step stays visible; CDC comes later |
| Front end | React, TypeScript, Vite, Pico CSS | Small, with little styling work |
| Local setup | Docker Compose | One command for PostgreSQL and RabbitMQ |

Deliberately left out: login, cart, real payments, micro-frontends, Kafka, Kubernetes, tracing and alerts.

## Plan for the first week

| Day | Goal | Done |
|---|---|---|
| 1 | Set up the Windows laptop (1–2 hours); skeleton; Order → Inventory through RabbitMQ, published directly | [ ] |
| 2 | Show the dual-write bug, then add the outbox | [ ] |
| 3 | Deliver messages twice; make consumers idempotent; create the empty Payment service | [ ] |
| 4 | Wallet in Payment; saga with compensation | [ ] |
| 5 | Timeouts and dead-letter queue | [ ] |
| 6 | Front end: product list, "Buy", status polling | [ ] |
| 7 | Error states, double-click protection, notes | [ ] |

If time runs short, cut from the end. Keep the outbox and the saga.

## Later

- Sales report fed by CDC: `orders` table → Debezium → RabbitMQ → `daily_sales`
- Server-sent events instead of polling
- Circuit breaker on the product and balance calls
- Shipping and notification services
- Tracing, alerts and a postmortem

## Failures to demonstrate

| # | Experiment | Prediction | Result |
|---|---|---|---|
| 1 | Broker goes down just after an order is saved | | |
| 2 | The same message is delivered twice | | |
| 3 | Wallet has too little money | | |
| 4 | Payment service is down, then recovers | | |
| 5 | Many orders for the last item | | |

For each: predict → build → break → explain → record the decision (ADR in `docs/adr/`).

## Planned layout

```
.
├── README.md
├── compose.yaml
├── docs/                 # design.md, adr/, experiments/
├── web/
├── order-service/
├── inventory-service/
└── payment-service/
```

## References

| Source | Use it for |
|---|---|
| [Shopify: scaling inventory reservations](https://shopify.engineering/scaling-inventory-reservations) | Reserving stock safely. Take the lessons, not the high-scale design |
| [microservices.io: saga](https://microservices.io/patterns/data/saga.html) | Saga and outbox patterns |
| [Eventuate saga example](https://github.com/eventuate-tram/eventuate-tram-sagas-examples-customers-and-orders) | An orchestrated saga in Java. Read it, but write your own |

## Next step

Write `docs/design.md`: API, tables, messages, order states and failure cases.
