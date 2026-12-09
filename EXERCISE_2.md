# Practice Challenge 2 — Telemetry Command Queue

**Independent mock exercise, not an official Swarm Aero prompt.**

Timebox: **120 minutes**. Language: **Java 21**. Run using the repository's existing Maven/Docker setup. This is a new standalone exercise: do not change the existing fleet telemetry endpoints or their tests.

## Scenario

An operations backend receives commands to send to autonomous aircraft. A vehicle may temporarily lose its network connection. Commands must remain queued until the vehicle polls for work. Duplicated client requests are common because clients retry after network timeouts.

Build a small **in-memory, thread-safe command queue** with the API below. No database, Kafka, authentication, or frontend is required.

## API

- `POST /api/commands` — enqueue a command. Body: `{"vehicleId":"unit-17","commandId":"cmd-42","payload":"RETURN_HOME","priority":5}`. Return HTTP **201** for a new command and **200** for a duplicate with the same fields. Both return a JSON command snapshot.
- `GET /api/commands/next/{vehicleId}` — return the next queued command for that vehicle, or **204** if none. Retrieving the command must *not* remove it. Each vehicle can have **at most one IN_FLIGHT** command at once. Polling again returns the same IN_FLIGHT command until it is acknowledged.
- `POST /api/commands/{commandId}/ack` — acknowledge an IN_FLIGHT command. Return **200** with the updated snapshot. Return **409** if it exists but is not IN_FLIGHT, and **404** if it does not exist.
- `GET /api/commands/{commandId}` — return its snapshot or **404** if unknown.

## Rules

1. `commandId` is globally unique. Identical retries must not add another command. If an existing `commandId` is retried with different `vehicleId`, `payload`, or `priority`, reject with **409**.
2. Per vehicle, deliver the **highest priority** first (larger integer = higher priority). Break equal-priority ties by **earliest insertion**.
3. One vehicle's commands must never block delivery to another vehicle.
4. Commands have statuses `QUEUED`, `IN_FLIGHT`, and `ACKED`. Allowed transitions: `QUEUED -> IN_FLIGHT -> ACKED`.
5. Repeated ACK on an already ACKED command is **idempotent**: return HTTP **200** and do not modify state.
6. Invalid JSON fields return **400**: blank vehicle ID, blank command ID, blank payload, missing priority, or priority outside 0–10. Missing fields must not silently default to valid values.
7. Concurrency: simultaneous `POST` retries for the same ID must produce one stored command; simultaneous polls for the same vehicle cannot dispatch two different commands.
8. Storage is in memory. Data can be lost on restart; explain this limitation in your notes.

### Sample flow

```text
POST command cmd-a priority 2  -> 201 QUEUED
POST command cmd-b priority 9  -> 201 QUEUED
GET  /api/commands/next/unit-17 -> cmd-b IN_FLIGHT
GET  /api/commands/next/unit-17 -> cmd-b IN_FLIGHT
POST /api/commands/cmd-b/ack   -> cmd-b ACKED
GET  /api/commands/next/unit-17 -> cmd-a IN_FLIGHT
```

## Starter files

- `src/main/java/dev/practicetest/fleet/commands/CommandQueue.java` — implement storage, ordering, deduplication, state transitions and concurrency.
- `src/main/java/dev/practicetest/fleet/commands/CommandController.java` — implement request validation, route behavior and HTTP status handling.
- `src/main/java/dev/practicetest/fleet/commands/CommandRequest.java` — input record.
- `src/main/java/dev/practicetest/fleet/commands/CommandSnapshot.java` — immutable output record.
- `src/test/java/dev/practicetest/fleet/commands/CommandQueueTest.java` — initial tests; add your own.

**Intentional TODOs:** The queue currently throws `UnsupportedOperationException` and the controller returns `501 Not Implemented`. Your job is to change this. Do not use this file as a solution guide.

## Running

```bash
docker compose --profile test run --rm tests
docker compose up --build
```

Or, if Java 21 + Maven are available locally: `mvn test` and `mvn spring-boot:run`.

The existing fleet exercise already contains failing tests. To focus only on this challenge, run:

```bash
mvn -Dtest=CommandQueueTest test
```

With Docker:

```bash
docker compose --profile test run --rm tests mvn -B -Dtest=CommandQueueTest test
```

## Timing

- 0–15m: understand the API, inspect code and tests.
- 15–60m: implement queue, ordering and idempotency.
- 60–90m: implement HTTP endpoints and validation.
- 90–110m: add edge-case and concurrency tests.
- 110–120m: run checks, document trade-offs and commit.

## Design review questions

- Why doesn't `ConcurrentHashMap` automatically make a multi-step operation atomic?
- What's the trade-off of coarse-grained locking versus per-vehicle locks?
- What happens when a client times out after sending an ACK?
- Why does in-memory state fail with multiple replicas?
- What would you change for 10,000 vehicles or durable delivery?
- How would you handle an IN_FLIGHT command that never gets acknowledged (extension only)?

Reviewers may ask for a live demo. Be ready to explain what your code does without relying on AI output.

**Not required:** background delivery, auto retries, deadlines, command expiration, database persistence, actual vehicle integration.
