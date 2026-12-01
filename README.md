# CQRS + DDD Training — Minimalist E-Shop

A **hands-on reference project** for learning Domain-Driven Design (DDD) and
Command Query Responsibility Segregation (CQRS) through a concrete, runnable
Spring Boot application.

The domain is a small online shop: customers browse a product catalogue and
place orders. That scope is intentionally tiny so you can focus entirely on
the *patterns*, not on business complexity.

---

## Table of Contents

1. [How to run](#how-to-run)
2. [Project map](#project-map)
3. [Domain-Driven Design](#domain-driven-design)
   - [The problem DDD addresses](#the-problem-ddd-addresses)
   - [Ubiquitous Language](#ubiquitous-language)
   - [Bounded Contexts](#bounded-contexts)
   - [Value Objects](#value-objects)
   - [Entities](#entities)
   - [Aggregates and Aggregate Roots](#aggregates-and-aggregate-roots)
   - [Domain Events](#domain-events)
   - [The Repository Pattern](#the-repository-pattern)
   - [Hexagonal Architecture (Ports & Adapters)](#hexagonal-architecture-ports--adapters)
4. [CQRS — Command Query Responsibility Segregation](#cqrs--command-query-responsibility-segregation)
   - [The problem CQRS addresses](#the-problem-cqrs-addresses)
   - [Commands](#commands)
   - [Command Handlers](#command-handlers)
   - [The Command Bus](#the-command-bus)
   - [Queries](#queries)
   - [Query Handlers](#query-handlers)
   - [The Query Bus](#the-query-bus)
   - [Read Models (Projections)](#read-models-projections)
   - [Projectors — bridging write to read](#projectors--bridging-write-to-read)
5. [The full request lifecycle](#the-full-request-lifecycle)
6. [API reference](#api-reference)
7. [What is simplified vs. production](#what-is-simplified-vs-production)
8. [Suggested reading order](#suggested-reading-order)
9. [Further reading](#further-reading)

---

## How to run

**Prerequisites:** Java 21+, Maven 3.8+

```bash
mvn spring-boot:run
```

The app starts on **http://localhost:8080**.  
An in-memory H2 database is seeded automatically with four products.  
The H2 console (useful for inspecting both write and read tables) is at:
**http://localhost:8080/h2-console** — JDBC URL: `jdbc:h2:mem:eshopdb`

Quick smoke-test via curl:

```bash
# List products (read side)
curl http://localhost:8080/catalog/products

# Place an order — replace <id> with a real product ID from the response above
curl -X POST http://localhost:8080/ordering/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-alice",
    "items": [{"productId": "<id>", "quantity": 2, "unitPrice": 49.99}]
  }'

# Confirm the order — replace <orderId>
curl -X POST http://localhost:8080/ordering/orders/<orderId>/confirm
```

---

## Project map

```
src/main/java/com/example/eshop/
│
├── shared/                         Shared kernel — framework-agnostic plumbing
│   ├── domain/
│   │   ├── AggregateRoot.java      Base class every aggregate extends
│   │   ├── DomainEvent.java        Base class for all domain events
│   │   └── DomainException.java    Business-rule violations
│   └── cqrs/
│       ├── Command.java            Marker interface
│       ├── CommandHandler.java     Generic handler interface
│       ├── CommandBus.java         Routes commands → handlers at runtime
│       ├── Query.java              Generic marker interface
│       ├── QueryHandler.java       Generic handler interface
│       └── QueryBus.java           Routes queries → handlers at runtime
│
├── catalog/                        Bounded Context: Product Catalogue
│   ├── domain/
│   │   ├── Product.java            ★ Aggregate Root
│   │   ├── ProductId.java          Value Object
│   │   ├── Money.java              Value Object
│   │   ├── ProductRegisteredEvent  Domain Event
│   │   └── ProductRepository.java  Repository port (interface only)
│   ├── application/
│   │   ├── RegisterProductCommand + Handler    Write path
│   │   ├── GetAllProductsQuery + Handler       Read path
│   │   ├── GetProductByIdQuery + Handler       Read path
│   │   └── ProductView.java                   Read model DTO
│   ├── infrastructure/
│   │   ├── ProductJpaRepository.java           Spring Data interface
│   │   └── ProductRepositoryAdapter.java       Implements the domain port
│   └── read/
│       ├── ProductProjection.java              Separate read-side table
│       ├── ProductProjectionRepository.java
│       └── ProductProjectionUpdater.java       ★ Projector: event → read model
│
└── ordering/                       Bounded Context: Order Management
    ├── domain/
    │   ├── Order.java              ★ Aggregate Root
    │   ├── OrderItem.java          Entity inside the aggregate
    │   ├── OrderId.java            Value Object
    │   ├── CustomerId.java         Value Object (cross-BC reference)
    │   ├── OrderStatus.java        Value Object (enum)
    │   ├── OrderPlacedEvent.java   Domain Event
    │   ├── OrderConfirmedEvent.java
    │   └── OrderRepository.java    Repository port
    ├── application/
    │   ├── PlaceOrderCommand + Handler
    │   ├── ConfirmOrderCommand + Handler
    │   ├── GetOrderByIdQuery + Handler
    │   ├── GetOrdersByCustomerQuery + Handler
    │   └── OrderView.java
    ├── infrastructure/
    │   ├── OrderJpaRepository.java
    │   └── OrderRepositoryAdapter.java
    └── read/
        ├── OrderProjection.java
        ├── OrderItemProjection.java
        ├── OrderProjectionRepository.java
        └── OrderProjectionUpdater.java         ★ Projector
```

---

## Domain-Driven Design

### The problem DDD addresses

Traditional layered applications tend to model the database first: you design
tables, generate entities from them, and business logic ends up scattered across
services and controllers. The result is an **anemic domain model** — objects with
getters and setters, no behaviour, and business rules hidden in transaction
scripts.

DDD inverts this. You start by modelling the **domain** — the subject matter the
software is about. The database becomes an implementation detail. Code reads like
the business; a domain expert who has never written Java can follow the method
names and understand what the system does.

This project uses an e-shop domain. The domain experts are product managers and
shop operators. Their vocabulary — not technical jargon — is what should appear
in the code.

---

### Ubiquitous Language

The single most important DDD practice is establishing a **shared vocabulary**
used consistently by developers *and* domain experts in conversations, diagrams,
tickets, and code.

| Wrong (technical) | Right (domain) |
|---|---|
| `createRecord()` | `register()` |
| `updateStatus()` | `confirm()`, `cancel()` |
| `User` | `Customer` |
| `insert into orders` | `place an order` |
| `status = 1` | `OrderStatus.PENDING` |

Wherever you see a method in this project, it uses the domain term:

- [`Product.register()`](src/main/java/com/example/eshop/catalog/domain/Product.java) — not `new Product()` or `createProduct()`
- [`Order.place()`](src/main/java/com/example/eshop/ordering/domain/Order.java) — not `createOrder()`
- [`Order.confirm()`](src/main/java/com/example/eshop/ordering/domain/Order.java) — not `setStatus(CONFIRMED)`
- [`OrderStatus.PENDING`](src/main/java/com/example/eshop/ordering/domain/OrderStatus.java) — a business concept, not a magic integer

The rule: if a domain expert would not recognise the word, it does not belong in
domain code.

---

### Bounded Contexts

A large domain has many sub-domains. If you try to build a single unified model
that works for all of them, it becomes a mess — different teams define "Product"
differently, they fight over the schema, and changes in one area break another.

A **Bounded Context** is an explicit boundary inside which a particular model
applies. Each context has its own *ubiquitous language* and its own classes.

This project has two bounded contexts:

**Catalog** (`catalog/`) — answers the question "what items do we sell?"
- A `Product` here has a name, a price, and a stock level.
- Vocabulary: *register*, *catalogue*, *stock*, *price*.

**Ordering** (`ordering/`) — answers the question "what has a customer bought?"
- An `Order` here has a customer reference, a list of line items, and a status.
- The word "product" in this context means only a foreign reference (a `String productId`) — it carries no price or name, because the Ordering context does not need that data.

Look at [`CustomerId`](src/main/java/com/example/eshop/ordering/domain/CustomerId.java):
it is simply a wrapper around a `String`. The Customer aggregate (which would
live in an Identity context) is referenced only by its ID. The Ordering context
does not import any class from a hypothetical Identity package — it holds only
the identifier it needs.

This is called an **anti-corruption layer** at its simplest: the boundary is
explicit, and each context owns its model.

> **Why does this matter?**  
> Two teams can evolve Catalog and Ordering independently. A change to how
> products are priced does not force a redeployment of the ordering service.
> In a microservices architecture, bounded contexts often map 1:1 to services.

---

### Value Objects

A **Value Object** has no identity. Two instances are equal if their *values*
are equal. They are always immutable.

Classic examples: a monetary amount, a colour, a postal address, a date range.
"The colour red" is the same colour red regardless of which object represents it.
Replacing one `Money(49.99, "EUR")` with another `Money(49.99, "EUR")` changes
nothing.

In this project, Value Objects are Java `record`s where possible:

| Class | Why it is a Value Object |
|---|---|
| [`ProductId`](src/main/java/com/example/eshop/catalog/domain/ProductId.java) | Two product IDs with the same UUID string are identical. |
| [`OrderId`](src/main/java/com/example/eshop/ordering/domain/OrderId.java) | Same pattern. |
| [`CustomerId`](src/main/java/com/example/eshop/ordering/domain/CustomerId.java) | A reference to a customer. No mutable state. |
| [`OrderStatus`](src/main/java/com/example/eshop/ordering/domain/OrderStatus.java) | An enum — the canonical Value Object type. |
| [`Money`](src/main/java/com/example/eshop/catalog/domain/Money.java) | An amount plus a currency. Cannot be negative (enforced in constructor). |

[`Money`](src/main/java/com/example/eshop/catalog/domain/Money.java) is not a
`record` because it needs `@Embeddable` for JPA persistence. It still enforces
its invariant (`amount >= 0`) in its constructor — no setter, effectively
immutable for callers.

Value Objects are the right tool when:
- Identity does not matter (you care about the *value*, not which object holds it).
- The concept is naturally immutable.
- You want the type system to prevent mixing up different kinds of IDs (passing a `CustomerId` where an `OrderId` is expected becomes a compile error).

---

### Entities

An **Entity** has identity — it is tracked by a unique ID even when its data
changes. Two Customer objects with the same ID are the *same* customer,
regardless of whether the name has been updated.

[`OrderItem`](src/main/java/com/example/eshop/ordering/domain/OrderItem.java) is
an entity inside the Order aggregate. It represents one line in an order. Even
though it has fields (productId, quantity, unitPrice), it is treated as an entity
because two order items for the same product but different quantities are distinct
items in the order.

That said, `OrderItem` has no repository and cannot be accessed outside its
containing `Order`. It is only an entity *within the aggregate boundary* — which
leads us to the most important structural concept in DDD.

---

### Aggregates and Aggregate Roots

An **Aggregate** is a cluster of domain objects (entities and value objects)
that are treated as a single unit for the purpose of data changes.

The **Aggregate Root** is the single entry point to that cluster. External code
only ever holds a reference to the root, never to the internal entities.

#### Why aggregates exist

Consider an `Order` with `OrderItem`s. Business rules span the whole cluster:

- An order must have at least one item.
- The total amount is calculated across all items.
- You cannot add items to a confirmed order.

If external code could reach `OrderItem` directly and mutate it, these rules
could be bypassed. The aggregate enforces that all mutations go through one
controlled entry point.

#### The Order aggregate

[`Order`](src/main/java/com/example/eshop/ordering/domain/Order.java) is the
Aggregate Root. It owns a list of
[`OrderItem`](src/main/java/com/example/eshop/ordering/domain/OrderItem.java)s.

```java
// You can only place an order through the root factory method.
// The invariant "at least one item" is enforced here.
public static Order place(OrderId orderId, CustomerId customerId, List<OrderLine> lines) {
    if (lines == null || lines.isEmpty())
        throw new DomainException("An order must contain at least one item");
    ...
}

// Status transitions are controlled by the root.
public void confirm() {
    if (status != OrderStatus.PENDING)
        throw new DomainException("Only a PENDING order can be confirmed");
    this.status = OrderStatus.CONFIRMED;
    ...
}
```

There is no `order.getItems().get(0).setQuantity(5)`. The list returned by
`getItems()` is unmodifiable. All mutations must go through `Order`'s methods.

#### The Product aggregate

[`Product`](src/main/java/com/example/eshop/catalog/domain/Product.java) is
simpler — it has no internal entities, only value objects. Its invariants are:

- A name is required.
- Initial stock cannot be negative.
- Price must be non-negative (enforced by `Money`).

The factory method `Product.register()` is the only way to create a valid
`Product`. There is no public constructor.

#### The base class

[`AggregateRoot`](src/main/java/com/example/eshop/shared/domain/AggregateRoot.java)
provides the event-collection mechanism: aggregates call `registerEvent()` to
accumulate domain events during a state change. The command handler drains them
with `pullDomainEvents()` after saving and publishes them. This guarantees events
are only published for state that was successfully persisted.

---

### Domain Events

A **Domain Event** records that something meaningful happened in the domain — in
the past tense, because it is a fact about history.

Naming convention: `SomethingHappenedEvent`.

| Event | Raised by | Meaning |
|---|---|---|
| [`ProductRegisteredEvent`](src/main/java/com/example/eshop/catalog/domain/ProductRegisteredEvent.java) | `Product.register()` | A new product is now in the catalogue. |
| [`OrderPlacedEvent`](src/main/java/com/example/eshop/ordering/domain/OrderPlacedEvent.java) | `Order.place()` | A customer has submitted an order. |
| [`OrderConfirmedEvent`](src/main/java/com/example/eshop/ordering/domain/OrderConfirmedEvent.java) | `Order.confirm()` | An order has been accepted and will be fulfilled. |

Events carry a **snapshot** of the data needed by subscribers. For example,
[`OrderPlacedEvent`](src/main/java/com/example/eshop/ordering/domain/OrderPlacedEvent.java)
carries the customer ID, the placed-at timestamp, and a list of `ItemSnapshot`
records (productId, quantity, unitPrice). The subscriber does not need to
re-query the write model — the event is self-contained.

The base class [`DomainEvent`](src/main/java/com/example/eshop/shared/domain/DomainEvent.java)
adds two fields that every event gets for free:

- `eventId` — a UUID, useful for deduplication.
- `occurredOn` — the instant the event was raised.

In this project, events are published synchronously within the same transaction
using Spring's `ApplicationEventPublisher`. In a production system, they would
typically be serialised to a message broker (Kafka, RabbitMQ) so subscribers
across service boundaries can react.

---

### The Repository Pattern

A **Repository** provides a collection-like interface for retrieving and storing
aggregates. From the domain's perspective, the repository behaves like an
in-memory collection: you `save()` an aggregate and `findById()` it back. How
it is physically stored is irrelevant to the domain.

Each aggregate root has exactly one repository. There is no repository for
`OrderItem` — items are only retrieved as part of their containing `Order`.

The repository **interface** lives in the domain layer:

- [`ProductRepository`](src/main/java/com/example/eshop/catalog/domain/ProductRepository.java)
- [`OrderRepository`](src/main/java/com/example/eshop/ordering/domain/OrderRepository.java)

These interfaces use only domain types (`ProductId`, `Order`, `Optional<Product>`).
They do not import Spring, JPA, or any infrastructure library.

---

### Hexagonal Architecture (Ports & Adapters)

The repository interfaces are **ports**: contracts defined by the domain,
pointing *outward* to infrastructure. The concrete implementations are
**adapters**: they fulfil the contract using whatever technology is available.

```
Domain layer                     Infrastructure layer
─────────────────────────────    ────────────────────────────
ProductRepository (port/interface)  ←  ProductRepositoryAdapter (adapter)
                                              │
                                     ProductJpaRepository (Spring Data)
                                              │
                                          H2 database
```

The domain never references Spring Data. If you swapped H2 for PostgreSQL, or
Spring Data for JDBC, only the adapter changes. The domain and all business logic
remain untouched.

Adapters:
- [`ProductRepositoryAdapter`](src/main/java/com/example/eshop/catalog/infrastructure/ProductRepositoryAdapter.java)
- [`OrderRepositoryAdapter`](src/main/java/com/example/eshop/ordering/infrastructure/OrderRepositoryAdapter.java)

Spring Data JPA interfaces (package-private — only the adapters use them):
- [`ProductJpaRepository`](src/main/java/com/example/eshop/catalog/infrastructure/ProductJpaRepository.java)
- [`OrderJpaRepository`](src/main/java/com/example/eshop/ordering/infrastructure/OrderJpaRepository.java)

---

## CQRS — Command Query Responsibility Segregation

### The problem CQRS addresses

In a traditional CRUD application, the same model (the same JPA entity, the
same service method) handles both reads and writes. This creates tension:

- **Writes** need to enforce business rules, maintain invariants, and emit events.
  They work best with a rich domain model — aggregates, value objects, encapsulation.
- **Reads** need to return data quickly, often joining many tables, reshaping
  results for different screens, and serving high concurrency. They work best
  with flat, denormalised, query-optimised views.

A `Product` aggregate is excellent at protecting stock invariants but is a poor
vehicle for rendering a product listing page that needs the product's category
name, its average rating, and whether it is currently in a user's wishlist.

CQRS solves this by splitting the model in two:

- The **Command side** (write model) is responsible for state changes and
  invariant enforcement. It uses the full DDD aggregate model.
- The **Query side** (read model) is responsible for answering questions about
  the current state. It uses whatever representation is most convenient for
  the consumer — flat records, denormalised tables, even a different database.

The two sides communicate exclusively through **Domain Events**: when the write
side changes state, it emits an event; a listener on the read side updates its
own store accordingly.

---

### Commands

A **Command** is an instruction to do something. It is named in the imperative:
`RegisterProduct`, `PlaceOrder`, `ConfirmOrder`.

Commands:
- Express *intent*, not data. They say "please do X" rather than "set field Y to value Z".
- Are immutable (records in Java).
- Carry all the data needed to perform the operation.
- Target *one* aggregate.
- Either succeed entirely or fail with a domain exception — no partial changes.

```java
public record RegisterProductCommand(
    String     name,
    BigDecimal price,
    int        stock
) implements Command {}
```

Command classes:
- [`RegisterProductCommand`](src/main/java/com/example/eshop/catalog/application/RegisterProductCommand.java)
- [`PlaceOrderCommand`](src/main/java/com/example/eshop/ordering/application/PlaceOrderCommand.java)
- [`ConfirmOrderCommand`](src/main/java/com/example/eshop/ordering/application/ConfirmOrderCommand.java)

---

### Command Handlers

A **Command Handler** contains the application logic for executing one command.
It is not domain logic (that lives in the aggregate), and it is not
infrastructure logic (that lives in the adapter). It is the *orchestrator*:

1. Translate command data into domain types.
2. Load the aggregate from its repository (or create it via factory method).
3. Call the domain method on the aggregate.
4. Persist the aggregate.
5. Drain and publish the domain events raised by the aggregate.

```java
@Override
@Transactional
public void handle(RegisterProductCommand command) {
    ProductId productId = ProductId.generate();
    Money     price     = Money.euros(command.price());

    // Step 2+3: aggregate creation + business logic
    Product product = Product.register(productId, command.name(), price, command.stock());

    // Step 4: persist
    productRepository.save(product);

    // Step 5: publish events for the read side
    for (DomainEvent event : product.pullDomainEvents()) {
        eventPublisher.publishEvent(event);
    }
}
```

Command handlers:
- [`RegisterProductCommandHandler`](src/main/java/com/example/eshop/catalog/application/RegisterProductCommandHandler.java)
- [`PlaceOrderCommandHandler`](src/main/java/com/example/eshop/ordering/application/PlaceOrderCommandHandler.java)
- [`ConfirmOrderCommandHandler`](src/main/java/com/example/eshop/ordering/application/ConfirmOrderCommandHandler.java)

Command handlers return `void`. If the caller needs to know the ID of the
created aggregate, the typical solution is either to generate the ID on the
client side (and send it in the command) or to look it up immediately after
with a query.

---

### The Command Bus

The [`CommandBus`](src/main/java/com/example/eshop/shared/cqrs/CommandBus.java)
is a dispatcher. It decouples the caller (a REST controller) from the handler
implementation. The controller does not import or know about the handler class.

```
Controller  ──dispatch(command)──►  CommandBus  ──handle(command)──►  Handler
```

At startup, the `CommandBus` introspects all Spring beans that implement
`CommandHandler<C>`, resolves `C` via `ResolvableType`, and builds a
`Map<Class<?>, CommandHandler<?>>`. Dispatching is then a single map lookup
followed by a cast.

The [`CommandHandler`](src/main/java/com/example/eshop/shared/cqrs/CommandHandler.java)
interface is generic — it enforces that each handler declares exactly which
command type it handles, and that the dispatcher can wire them at startup
without any manual registration.

---

### Queries

A **Query** is a request for information. It is named as a question:
`GetAllProducts`, `GetOrderById`, `GetOrdersByCustomer`.

Queries:
- Never modify state.
- Carry filter parameters.
- Declare their return type as a generic parameter: `Query<List<ProductView>>`.

```java
public record GetAllProductsQuery() implements Query<List<ProductView>> {}

public record GetProductByIdQuery(String productId) implements Query<Optional<ProductView>> {}
```

Query classes:
- [`GetAllProductsQuery`](src/main/java/com/example/eshop/catalog/application/GetAllProductsQuery.java)
- [`GetProductByIdQuery`](src/main/java/com/example/eshop/catalog/application/GetProductByIdQuery.java)
- [`GetOrderByIdQuery`](src/main/java/com/example/eshop/ordering/application/GetOrderByIdQuery.java)
- [`GetOrdersByCustomerQuery`](src/main/java/com/example/eshop/ordering/application/GetOrdersByCustomerQuery.java)

---

### Query Handlers

A **Query Handler** reads from the read model and returns a result. It has no
side effects. It never loads an aggregate. It reads directly from the projection
store (a table or view that is optimised for display).

```java
@Override
public List<ProductView> handle(GetAllProductsQuery query) {
    // Reads from product_projections, NOT from the products aggregate table.
    return projections.findAll().stream()
        .map(p -> new ProductView(p.getProductId(), p.getName(), ...))
        .toList();
}
```

Query handlers:
- [`ProductQueryHandler`](src/main/java/com/example/eshop/catalog/application/ProductQueryHandler.java)
  (contains `GetAll` and `GetById` as inner classes)
- [`OrderQueryHandler`](src/main/java/com/example/eshop/ordering/application/OrderQueryHandler.java)
  (contains `GetById` and `GetByCustomer` as inner classes)

> **Why inner classes?**  
> Java's type erasure forbids a single class from implementing `QueryHandler<A, X>`
> and `QueryHandler<B, Y>` simultaneously (the JVM sees two implementations of the
> same erased interface). Inner static classes each implement one parameterised
> variant cleanly while keeping related handlers co-located.

---

### The Query Bus

The [`QueryBus`](src/main/java/com/example/eshop/shared/cqrs/QueryBus.java) mirrors
the `CommandBus` but returns a typed result. It walks the class hierarchy of
each registered handler to find all `QueryHandler<Q, R>` interface declarations
(necessary to discover inner static classes), then builds a lookup map.

```
Controller  ──dispatch(query)──►  QueryBus  ──handle(query)──►  Handler  ──►  result
```

The generic parameter on `Query<R>` makes the return type visible in the caller:

```java
// The compiler knows this returns List<ProductView>
List<ProductView> products = queryBus.dispatch(new GetAllProductsQuery());
```

---

### Read Models (Projections)

A **Read Model** is a data structure optimised for a specific query. It is not
the aggregate. It is not a DTO wrapping the aggregate. It is an *independent
representation* of the same data, shaped entirely by what the query consumer
needs.

In this project, every aggregate table has a corresponding projection table:

| Write table | Read table |
|---|---|
| `products` | `product_projections` |
| `orders` + `order_items` | `order_projections` + `order_projection_items` |

The projection tables may contain:
- Different column names.
- Denormalised data (data from multiple aggregates combined).
- Pre-computed values (totals, counts).
- Data in a different format (e.g. JSON strings).

Read model classes:
- [`ProductView`](src/main/java/com/example/eshop/catalog/application/ProductView.java) — the DTO returned to the API consumer.
- [`ProductProjection`](src/main/java/com/example/eshop/catalog/read/ProductProjection.java) — the JPA entity for the read table.
- [`OrderView`](src/main/java/com/example/eshop/ordering/application/OrderView.java) — includes a nested `ItemView` list and a pre-computed `totalAmount`.
- [`OrderProjection`](src/main/java/com/example/eshop/ordering/read/OrderProjection.java) — the JPA entity for the read table.
- [`OrderItemProjection`](src/main/java/com/example/eshop/ordering/read/OrderItemProjection.java) — an `@Embeddable` within the order projection.

The read model is **always consistent with the last committed write** in this
project (synchronous projection update in the same transaction). In an
event-sourced system the read model is typically *eventually consistent* — it
may lag slightly behind the write side, which is acceptable for most queries.

---

### Projectors — bridging write to read

A **Projector** (or Event Handler) listens to domain events from the write side
and updates the read model accordingly. It is the only place that writes to the
projection tables.

```java
// ProductProjectionUpdater.java
@EventListener
public void on(ProductRegisteredEvent event) {
    ProductProjection projection = new ProductProjection(
        event.getProductId().value(),
        event.getName(),
        event.getPrice().getAmount(),
        event.getPrice().getCurrency(),
        event.getInitialStock()
    );
    repository.save(projection);
}
```

Projectors:
- [`ProductProjectionUpdater`](src/main/java/com/example/eshop/catalog/read/ProductProjectionUpdater.java)
- [`OrderProjectionUpdater`](src/main/java/com/example/eshop/ordering/read/OrderProjectionUpdater.java)

The `OrderProjectionUpdater` handles two events:
- `OrderPlacedEvent` → creates the projection row and its item rows.
- `OrderConfirmedEvent` → updates the `status` field to `"CONFIRMED"`.

This shows an important property: the read model can be **rebuilt from scratch**
by replaying all domain events in order. If you need a new read model (a new
query shape), you create a new projector and replay history. The write side is
untouched.

---

## The full request lifecycle

### Write path: placing an order

```
POST /ordering/orders
        │
        ▼
OrderingController.placeOrder()           ← api layer, parses HTTP
        │  dispatch(PlaceOrderCommand)
        ▼
CommandBus.dispatch()                     ← shared cqrs, routes by type
        │  handle(command)
        ▼
PlaceOrderCommandHandler.handle()         ← application layer, orchestrates
        │  Order.place(orderId, customerId, lines)
        ▼
Order (Aggregate Root)                    ← domain layer, enforces invariants
  • checks: lines not empty
  • creates OrderItem for each line
  • registers OrderPlacedEvent
        │
        ▼
OrderRepository.save(order)               ← domain port
        │
        ▼
OrderRepositoryAdapter → Spring Data JPA  ← infrastructure
        │  (SQL INSERT into orders + order_items)
        │
        ▼ (after save)
ApplicationEventPublisher.publishEvent(OrderPlacedEvent)
        │
        ▼
OrderProjectionUpdater.on(OrderPlacedEvent)   ← read layer
  (SQL INSERT into order_projections + order_projection_items)
```

### Read path: getting an order

```
GET /ordering/orders/{id}
        │
        ▼
OrderingController.getOrder()             ← api layer
        │  dispatch(GetOrderByIdQuery)
        ▼
QueryBus.dispatch()                       ← shared cqrs
        │  handle(query)
        ▼
OrderQueryHandler.GetById.handle()        ← application layer
        │  findByOrderId(id)
        ▼
OrderProjectionRepository (Spring Data)   ← reads from order_projections only
        │
        ▼
OrderView record (assembled from projection)
        │
        ▼
JSON response
```

Notice that the read path **never touches the `orders` or `order_items` tables**.
It reads exclusively from `order_projections` and `order_projection_items`.
The write aggregate and the read model are entirely separate database tables,
updated through entirely separate code paths.

---

## API reference

### Catalog

| Method | Path | Body | Description |
|--------|------|------|-------------|
| `POST` | `/catalog/products` | `{"name":"…","price":49.99,"stock":100}` | Register a new product |
| `GET`  | `/catalog/products` | — | List all products |
| `GET`  | `/catalog/products/{id}` | — | Get a single product |

### Ordering

| Method | Path | Body | Description |
|--------|------|------|-------------|
| `POST` | `/ordering/orders` | `{"customerId":"…","items":[{"productId":"…","quantity":1,"unitPrice":49.99}]}` | Place an order |
| `POST` | `/ordering/orders/{id}/confirm` | — | Confirm a pending order |
| `GET`  | `/ordering/orders/{id}` | — | Get a single order |
| `GET`  | `/ordering/orders?customerId={id}` | — | Get all orders for a customer |

---

## What is simplified vs. production

This project is intentionally minimal. Here are the deliberate simplifications
and what a production system would do instead.

### Synchronous projection updates

Events are published and projections updated **inside the same transaction** as
the write. This guarantees consistency but means every command pays the cost of
updating the read store.

Production alternative: publish events to a message broker (Kafka, RabbitMQ)
after the transaction commits (`@TransactionalEventListener(AFTER_COMMIT)`).
Projectors run as separate consumers. The read model is eventually consistent
but the write path is decoupled from the read path.

### Single database for read and write

Both the write-side aggregate tables (`products`, `orders`, `order_items`) and
the read-side projection tables (`product_projections`, `order_projections`,
`order_projection_items`) live in the same H2 database.

Production alternative: a completely separate read store — Elasticsearch for
full-text search, Redis for high-speed lookups, a denormalised PostgreSQL read
replica. The read store technology is chosen based on the query requirements, not
the write constraints.

### No event store / event sourcing

Aggregates are stored as their current state (a row in a table). Domain events
are raised transiently and consumed immediately but are not persisted.

Event Sourcing takes CQRS further: instead of storing the current state, you
store the full sequence of events that led to that state. The current state is
derived by replaying events. This gives you a complete audit log and the ability
to rebuild any read model at any point in time. It is significantly more
complex and is not demonstrated here.

### No command validation layer

Commands are accepted and immediately dispatched. A production system would have
a validation layer (e.g. Bean Validation annotations on command fields, or an
explicit `Validator` chain) that rejects syntactically invalid commands before
they reach the handler.

### Price is provided by the client

When placing an order, the client sends the `unitPrice` per line. In a real
system the price would be fetched from the Catalog context server-side (to
prevent manipulation) using either a direct query or a domain service that
crosses the bounded context boundary.

### No authentication or authorisation

Customer identity is a plain string. There is no JWT, session, or access control.

### No optimistic locking

The aggregate tables have no `version` column. In a concurrent environment,
two simultaneous commands on the same aggregate could cause a lost update. JPA
optimistic locking (`@Version`) would prevent this.

---

## Suggested reading order

If you are new to these patterns, work through the code in this order:

1. [`AggregateRoot`](src/main/java/com/example/eshop/shared/domain/AggregateRoot.java)
   and [`DomainEvent`](src/main/java/com/example/eshop/shared/domain/DomainEvent.java) — the building blocks.
2. [`Product`](src/main/java/com/example/eshop/catalog/domain/Product.java) — the simplest aggregate. See how the factory method enforces invariants and raises an event.
3. [`Order`](src/main/java/com/example/eshop/ordering/domain/Order.java) — a richer aggregate with internal entities, state transitions, and two domain events.
4. [`Command`](src/main/java/com/example/eshop/shared/cqrs/Command.java) →
   [`RegisterProductCommand`](src/main/java/com/example/eshop/catalog/application/RegisterProductCommand.java) →
   [`RegisterProductCommandHandler`](src/main/java/com/example/eshop/catalog/application/RegisterProductCommandHandler.java) →
   [`CommandBus`](src/main/java/com/example/eshop/shared/cqrs/CommandBus.java) — the full write path for one operation.
5. [`ProductProjectionUpdater`](src/main/java/com/example/eshop/catalog/read/ProductProjectionUpdater.java) — how the write side feeds the read side.
6. [`ProductProjection`](src/main/java/com/example/eshop/catalog/read/ProductProjection.java) →
   [`ProductQueryHandler`](src/main/java/com/example/eshop/catalog/application/ProductQueryHandler.java) →
   [`QueryBus`](src/main/java/com/example/eshop/shared/cqrs/QueryBus.java) — the full read path.
7. [`CatalogController`](src/main/java/com/example/eshop/catalog/api/CatalogController.java) — see how thin the HTTP layer is: it only translates HTTP verbs into commands and queries.
8. Repeat steps 4–7 for the Ordering context, which adds the `confirm()` state transition.

---

## Further reading

**Books:**
- *Domain-Driven Design* — Eric Evans (the original "blue book", dense but foundational)
- *Implementing Domain-Driven Design* — Vaughn Vernon (more practical, the "red book")
- *Domain-Driven Design Distilled* — Vaughn Vernon (shorter introduction)
- *Patterns, Principles, and Practices of Domain-Driven Design* — Scott Millett & Nick Tune

**Articles:**
- Martin Fowler — [CQRS](https://martinfowler.com/bliki/CQRS.html)
- Martin Fowler — [Event Sourcing](https://martinfowler.com/eaaDev/EventSourcing.html)
- Martin Fowler — [Bounded Context](https://martinfowler.com/bliki/BoundedContext.html)
- Greg Young — [CQRS Documents](https://cqrs.files.wordpress.com/2010/11/cqrs_documents.pdf) (original paper)

**Next steps with this codebase:**
- Add optimistic locking (`@Version` on aggregates).
- Write domain unit tests that test aggregate invariants in isolation (no Spring, no database).
- Replace the synchronous `@EventListener` with `@TransactionalEventListener(AFTER_COMMIT)` and observe eventual consistency.
- Add a third bounded context (e.g. `inventory/`) and implement cross-context communication via domain events.
- Persist the events themselves (event store) and rebuild a projection from scratch by replaying them.
# cqrs-training
# cqrs-training
