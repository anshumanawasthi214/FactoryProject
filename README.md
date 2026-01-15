# Factory Event Backend System

## Overview
The Factory Event Backend System is a **thread-safe Spring Boot backend application** that ingests machine-generated events in batches, deduplicates and updates them deterministically, and exposes time-window based statistics.

The system is designed to:
- Process **high-volume batch ingestion**
- Handle **concurrent requests safely**
- Ensure **correct deduplication and updates**
- Provide **accurate statistical insights**
- Run fully **locally using Spring Tool Suite (STS)**

---

## Tech Stack
- Java 21  
- Spring Boot  
- Spring Web  
- Spring Data JPA  
- H2 In-Memory Database  
- Maven  
- JUnit 5  
- Spring Tool Suite (STS)

---

## Architecture

The application follows a **layered architecture** with clear separation of concerns:

### Controller Layer
- Exposes REST APIs
- Handles HTTP request/response mapping
- Delegates business logic to the service layer

### Service Layer
- Core business logic
- Deduplication and update rules
- Validation enforcement
- Statistics computation
- Marked transactional for data consistency

### Repository Layer
- Database access using Spring Data JPA
- Enforces uniqueness constraints
- Optimized query execution

### Model Layer
- JPA entities mapped to database tables

### DTO Layer
- API request and response objects
- Keeps API contracts stable

---

## Data Model

### Event Entity
Each record represents a machine-generated event.

**Fields:**
- `id` – Primary key
- `eventId` – Unique business identifier
- `machineId`
- `eventTime` – Used for querying stats
- `receivedTime` – Used to resolve updates
- `durationMs`
- `defectCount`
- `payloadHash` – Used to compare payload equality

### Constraints
- Unique constraint on `eventId`
- Indexes on `machineId` and `eventTime`

These constraints enable **fast deduplication and efficient time-window queries**.

---

## Event Ingestion API

### Endpoint



### Processing Logic
For each event in the batch:

1. Validate input fields
2. Check if `eventId` already exists
3. If not present → insert
4. If present:
   - Same payload → dedupe (ignore)
   - Different payload:
     - Newer `receivedTime` → update
     - Older `receivedTime` → ignore

### Response
Returns counts of:
- Accepted events
- Deduplicated events
- Updated events
- Rejected events (with reasons)

---

## Deduplication & Update Strategy
- Deduplication key: `eventId`
- Payload equality determined using a hash
- Database-level uniqueness guarantees correctness
- Updates allowed only if `receivedTime` is newer

This ensures **deterministic behavior even under concurrency**.

---

## Thread Safety
Thread safety is achieved using:
- Database unique constraint on `eventId`
- Transactional service methods
- Atomic insert/update handling
- No explicit locking required

Concurrency behavior is validated using **multi-threaded integration tests**.

---

## Validation Rules
Events are rejected if:
- `durationMs < 0`
- `durationMs > 6 hours`
- `eventTime` is more than **15 minutes in the future**

### Special Rule
- `defectCount = -1`
  - Event is stored
  - Ignored in defect calculations

---

## Stats API

### Endpoint



### Time Window Semantics
- `start` → inclusive
- `end` → exclusive

### Metrics Returned
- `eventsCount`
- `defectsCount` (ignoring unknown defects)
- `avgDefectRate` (defects per hour)
- `status`
  - Healthy if avg defect rate < 2.0
  - Warning otherwise

All statistics are computed using **eventTime**.

---

## Performance Strategy

### Ingestion
- Batch processing within a single transaction
- Indexed lookups for deduplication
- Minimal logging in hot paths
- No blocking synchronization

### Database
- In-memory H2 database for fast I/O
- Indexed time-range scans
- Avoids N+1 queries

---

## Edge Cases Handled
- Duplicate events in the same batch
- Same `eventId` with different payloads
- Out-of-order event arrival
- Concurrent ingestion of identical events
- Unknown defect counts
- Empty result windows
- Start/end boundary correctness

---

## Assumptions
- `eventId` uniquely identifies an event
- Batch sizes are limited to hundreds or low thousands
- Updates are rare but possible
- Clock skew between machines is acceptable

---

## Testing Strategy
Minimum **8 mandatory test cases** including:
1. Identical duplicate deduplication
2. Newer update precedence
3. Older update ignored
4. Invalid duration rejection
5. Future event rejection
6. Unknown defects ignored
7. Time window boundary correctness
8. Thread-safety under concurrent ingestion

Tests are written using:
- `@SpringBootTest`
- `MockMvc`
- H2 in-memory database

---

## Setup & Run Instructions (Using STS)

### Prerequisites
- Java 21 installed
- Spring Tool Suite (STS)
- Maven

### Steps
1. Open **Spring Tool Suite**
2. File → Import → Existing Maven Project
3. Select the project root directory
4. Wait for Maven dependencies to resolve
5. Run the main Spring Boot application class

Alternatively, from terminal:
```bash
mvn clean install
mvn spring-boot:run
