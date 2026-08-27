# Lab 2: Mediator Topology

## Pattern

**Mediator topology**: A central orchestrator knows the sequence of calls and coordinates them, but each service (endpoint) contains its own business logic. The mediator is "dumb" — it just delegates and assembles responses. Services are "smart" — they implement their own rules.

## Architecture

```
[Producer REST] ---> [Mediator Route]
     |                    |
     +----> /process      +---> (call Pricing Service: InOut) ---> [pricing.service]
                           |                                        (calculates price)
                           |
                           +---> (call Inventory Service: InOut) -> [inventory.service]
                           |                                        (checks stock)
                           |
                           v
                    [Assemble responses]
                           |
                           v
                       [Response]
```

## Key Concepts

- **Orchestration**: The mediator route orchestrates the calls but doesn't decide business logic.
- **Distributed Intelligence**: Each service implements its own rules (Pricing calculates price, Inventory checks stock).
- **Explicit Coordination**: The mediator knows the order: pricing first, then inventory.
- **Request-Response Pattern**: Both calls use InOut (two-way) exchange pattern for immediate responses.

## Running

### Via Docker Compose

```bash
docker compose up --build
```

### Sending Requests

```bash
# Simple order request
curl -X POST http://localhost:8080/process \
  -H "Content-Type: application/json" \
  -d '{"orderId":"O001","sku":"widget-42","quantity":5}'

# Another order
curl -X POST http://localhost:8080/process \
  -H "Content-Type: application/json" \
  -d '{"orderId":"O002","sku":"gadget-99","quantity":10}'
```

### Viewing Logs

```bash
docker compose logs -f
```

Expected output (each service decides its own logic):
```
mediator-topology | [DEBUG] Mediator calling Pricing Service
mediator-topology | [Pricing Service] Received order: O001, Quantity: 5
mediator-topology | [Pricing Service] Calculated price: 149.95
mediator-topology | [DEBUG] Mediator calling Inventory Service
mediator-topology | [Inventory Service] Received order: O001, SKU: widget-42, Qty: 5
mediator-topology | [Inventory Service] Reserved 5 units (OK)
mediator-topology | [DEBUG] Mediator completed orchestration with results
```

## Cleanup

```bash
docker compose down --volumes
```

## Key Takeaways

1. **Loose coupling** — services don't know about each other; the mediator coordinates.
2. **Easier to extend** — add a new service step by adding a new call in the mediator.
3. **Each service owns its logic** — Pricing and Inventory implement their own rules independently.
4. **Compare with Broker Topology** (Lab 1) where routing logic is centralized.
5. **Trade-off**: Requires more explicit orchestration code in the mediator than broker routing.
