# Lab 1: Broker Topology

## Pattern

**Broker topology**: A central hub (the broker) contains the intelligence for routing decisions. Endpoints are "dumb" — they don't know about each other or about business rules. The broker decides where each message goes based on content.

## Architecture

```
[Producer REST] ---> [Artemis: orders.inbound queue]
                              |
                              v
                    [Broker Route: choice()
                   routes by orderType]
                              |
                   ___________|___________
                  |           |          |
                  v           v          v
         [Domestic Queue] [Intl Queue] [Priority Queue]
                  |           |          |
                  v           v          v
         [Domestic Consumer] [Intl Consumer] [Priority Consumer]
         (passive, just log)  (passive)      (passive)
```

## Key Concepts

- **Central Intelligence**: All routing logic is in `BrokerRoute.java` using `.choice()` DSL.
- **Dumb Endpoints**: Consumer routes simply receive and log — they never decide where to send messages.
- **Service Ignorance**: Domestic, International, and Priority services don't know about each other.

## Running

### Via Docker Compose

```bash
docker compose up --build
```

### Sending Orders

```bash
# Domestic order
curl -X POST http://localhost:8080/send \
  -H "Content-Type: application/json" \
  -d '{"orderId":"O001","orderType":"domestic","amount":100}'

# International order
curl -X POST http://localhost:8080/send \
  -H "Content-Type: application/json" \
  -d '{"orderId":"O002","orderType":"international","amount":250}'

# Priority order
curl -X POST http://localhost:8080/send \
  -H "Content-Type: application/json" \
  -d '{"orderId":"O003","orderType":"priority","amount":500}'
```

### Viewing Logs

```bash
docker compose logs -f
```

Expected output (broker decides routing):
```
broker-topology | [DEBUG] Broker received order: {"orderId":"O001",...}
broker-topology | [DEBUG] Routing to DOMESTIC queue
broker-topology | [DEBUG] [DOMESTIC] Processing order: O001 - Amount: 100
```

## Cleanup

```bash
docker compose down --volumes
```

## Key Takeaways

1. **Centralized routing** simplifies adding new rules (just modify the `.choice()` block).
2. **Service isolation** — adding a new endpoint type doesn't require changing existing consumers.
3. **Difficult to scale** — as more rules accumulate, the broker becomes a bottleneck.
4. Compare with **Mediator Topology** (Lab 2) where logic is distributed across services.
