# transaction-service
![CI](https://github.com/Demontrick/transaction-service/actions/workflows/ci.yml/badge.svg)
> Banking microservices don't fail gracefully by accident. 
> They're built that way.

A Spring Boot microservice handling banking transactions 
with strict status transitions, JWT-secured endpoints, 
and role-based access control — built for enterprise 
financial systems that cannot afford ambiguous state.

---

## The Problem

Banking systems process thousands of transactions daily. 
A transaction that moves from FAILED back to PENDING is 
not a bug — it's a compliance violation. State transitions 
must be enforced at the service layer, not trusted to the 
client.

## The Solution

Strict status machine enforced server-side: 
PENDING → COMPLETED → FAILED. Invalid transitions throw 
immediately. No silent failures, no ambiguous state.

---

## Stack

- Java 17 · Spring Boot 3.5.1
- Spring Security · JWT authentication
- Spring Data JPA · PostgreSQL
- Lombok — zero boilerplate
- JUnit 5 · Mockito — unit tested
- GitHub Actions CI

---

## Endpoints

## Endpoints
POST   /api/transactions              # Create transaction (USER/ADMIN)
GET    /api/transactions/account/{id} # Get by account (USER/ADMIN)
GET    /api/transactions/status/{s}   # Get by status (ADMIN only)
PATCH  /api/transactions/{id}/status  # Update status (ADMIN only)

All endpoints require Bearer JWT token.

---

## Status Transitions
PENDING → COMPLETED ✓
PENDING → FAILED    ✓
COMPLETED → FAILED  ✓
FAILED → anything   ✗ throws RuntimeException

---

## Key Engineering Decisions

**Status machine at service layer** — transitions enforced 
in business logic, not database constraints. Invalid state 
changes throw before any persistence occurs.

**Role-based endpoint access** — USER creates and views 
own transactions. ADMIN views all, updates status. 
Enforced via @PreAuthorize at method level.

**H2 in-memory for tests** — PostgreSQL for production, 
H2 for CI. Same JPA layer, no test pollution, fast CI runs.

**Stateless JWT** — no sessions, no server state. 
Every request is independently authenticated.

---

## Running Locally

```bash
# Start PostgreSQL
# Set environment variable:
JWT_SECRET=your_base64_secret

mvn spring-boot:run
```

---

## Running Tests

```bash
mvn test
```

5 JUnit 5 tests covering create, read, 
status transitions, and invalid state changes.

---

## CI

GitHub Actions runs full test suite on every push 
with PostgreSQL service container — Java 17, Maven.
