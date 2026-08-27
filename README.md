# Broker vs Mediator Topologies

This project demonstrates two fundamental integration topologies using Apache Camel and Apache Artemis: the **Broker** topology ("smart pipes, dumb endpoints") and the **Mediator** topology ("smart endpoints, dumb pipes").

## Overview

Both topologies solve the problem of coordinating multiple services, but they differ in where the intelligence lives:

- **Broker Topology**: A central hub (Camel route) contains all business logic for routing and decision-making. Endpoints are passive and know nothing about each other.
- **Mediator Topology**: A central orchestrator coordinates the sequence of calls but delegates business logic to individual services. Each service makes its own decisions.

## Labs

### 1. BrokerTopology

**Concept**: Intelligence is centralized in a broker component.

- REST endpoint `POST /send` accepts an order JSON with `orderType` (domestic, international, priority).
- Central `BrokerRoute` uses content-based routing (`.choice()`) to dispatch to the appropriate destination queue.
- Three consumer routes are passive — they only log the messages they receive.

**Key point**: The broker decides where each message goes. Endpoints don't know about each other.

```bash
cd 1.BrokerTopology
docker compose up --build
# In another terminal:
for i in {1..3}; do 
  curl -X POST http://localhost:8080/send -H "Content-Type: application/json" \
    -d '{"orderType":"domestic","amount":100}'
  sleep 1
done
```

### 2. MediatorTopology

**Concept**: Intelligence is distributed across services; the mediator orchestrates the sequence.

- REST endpoint `POST /process` starts the orchestration.
- Central `MediatorRoute` calls two services in sequence using request-response (InOut pattern):
  - `PricingService`: calculates the price based on order details.
  - `InventoryService`: checks and reserves inventory.
- The mediator assembles both responses into a combined result.

**Key point**: The mediator knows the order of operations but not the business rules. Each service implements its own logic.

```bash
cd 2.MediatorTopology
docker compose up --build
# In another terminal:
for i in {1..3}; do 
  curl -X POST http://localhost:8080/process -H "Content-Type: application/json" \
    -d '{"orderId":"O123","sku":"widget-42","quantity":5}'
  sleep 1
done
```

## Comparison

| Aspect | Broker | Mediator |
|--------|--------|----------|
| Logic location | Centralized | Distributed |
| Service knowledge | Services unaware of routing | Services aware of their rules |
| Scalability | Add endpoints passively | Add smart services |
| Changes | Modify broker for new rules | Modify individual services |
| Reuse | Harder (logic tied to broker) | Easier (services self-contained) |

## Cleanup

```bash
# After running either lab:
docker compose down --volumes
```

## References

- **Camel**: https://camel.apache.org/
- **Artemis**: https://activemq.apache.org/components/artemis/
- **EIP (Enterprise Integration Patterns)**: https://www.enterpriseintegrationpatterns.com/
