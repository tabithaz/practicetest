# Legion Practice — Real-Time Fleet State Sync

**Independent mock interview exercise; not an official Swarm Aero assessment or software.**

## Candidate briefing

You have **120 minutes** to improve this provided Java 21 / Spring Boot service. AI tools are permitted and encouraged, but you are expected to review their work critically, make technical decisions, and explain every aspect of your submission. Work on `main`, **commit and push early and often**, and make sure the final working version has been pushed before the deadline.

### Scenario

A fleet-monitoring backend receives telemetry from multiple autonomous vehicles. Network links are intermittent, so updates can be **duplicated**, **delayed**, and **delivered out of order**. Operators need each vehicle's most recent accepted state and an overview of which links may have gone stale.

The existing service exposes HTTP endpoints but contains intentional correctness problems.

### API

| Method | Path | Behavior |
| --- | --- | --- |
| GET | `/api/health` | `{"status":"ok"}` |
| POST | `/api/telemetry` | Accept telemetry and report whether stored |
| GET | `/api/vehicles` | Latest state of each known vehicle |
| GET | `/api/vehicles/{vehicleId}` | Latest state or 404 |
| GET | `/api/fleet/summary` | Fleet connectivity counts |

Sample POST body:

```json
{
  "vehicleId": "unit-17",
  "sequence": 42,
  "observedAt": "2026-12-11T18:30:00Z",
  "latitude": 37.7749,
  "longitude": -122.4194,
  "batteryPct": 73
}
```

Sequences are monotonically increasing **per vehicle**. `observedAt` is a vehicle-reported timestamp, which may not match the server's receipt time.

### Acceptance criteria

**P0 — Correctness / ordering**

1. First message for a vehicle establishes its state.
2. A **higher** sequence updates that vehicle.
3. An **equal or lower** sequence is ignored with `accepted=false`, `reason="duplicate_or_out_of_order"`, and the current `latestSequence`.
4. Simultaneous requests must never leave an older sequence stored in place of a newer one.
5. Sequences are independent between vehicles.

**P1 — Validation**

Reject invalid messages with HTTP **400** without modifying state: blank vehicle ID; negative sequence; missing `observedAt`; battery outside 0–100; latitude outside -90–90; longitude outside -180–180.

**P1 — Intermittent connectivity**

Implement `GET /api/fleet/summary` with integer `total`, `online`, and `stale` fields. A vehicle is **online** through 30 seconds after its most recently **accepted** telemetry was received by the server. After that it is stale, but remains known. Ignored duplicate/out-of-order messages must **not** refresh the last-received time. Use server receipt time, not vehicle timestamps.

**P2 — Delivery and quality**

- Add meaningful tests for sequencing, concurrency, validation, and staleness.
- Fill in `DESIGN_NOTES.md` with your runtime data flow, trade-offs, failure cases, scaling limitations, and an example of when you reviewed or rejected an AI suggestion.
- Make sure Docker builds and the service starts.
- Do not add Kafka, a distributed database, frontend, or other major infrastructure unless you can justify it.

### Deliberately open design decisions

Choose and briefly justify ordering of `GET /api/vehicles` results, error response conventions, and whether to persist state across restarts (persistence is **not required**). Think about how you would scale to 10,000 vehicles or multiple server replicas, but do not need to implement that.

## Getting started

Use Docker and Docker Compose (no local Maven installation needed):

```bash
docker compose up --build
```

Second terminal:

```bash
curl http://localhost:8080/api/health
curl http://localhost:8080/api/fleet/summary
curl -X POST http://localhost:8080/api/telemetry -H 'Content-Type: application/json' -d '{"vehicleId":"unit-17","sequence":42,"observedAt":"2026-12-11T18:30:00Z","latitude":37.7749,"longitude":-122.4194,"batteryPct":73}'
curl http://localhost:8080/api/vehicles/unit-17
```

Run tests:

```bash
docker compose --profile test run --rm tests
```

Alternatively, with local Java 21 and Maven: `mvn spring-boot:run` / `mvn test`.

**Some starter tests are intentionally failing.** They describe functionality to implement.

## Suggested 120-minute plan

- **00:00–00:15** Read README, run baseline, inspect tests, decide approach.
- **00:15–01:00** Fix ordering and concurrency; test and push.
- **01:00–01:30** Validate input and implement fleet summary; test and push.
- **01:30–01:45** Check edge cases, Docker, documentation; push.
- **01:45–02:00** Final verification and final push with a buffer.

## Follow-up review (30 minutes)

Be able to explain what happens to a sequence stream `20, 22, 21`; why `ConcurrentHashMap` alone doesn't make `get` + `put` atomic; how stale links are detected; what happens after restart; what breaks with two replicas; how memory scales; and exactly which AI-generated suggestions you accepted or rejected.

The grading emphasis for this **practice** exercise is: correctness 40%, validation/failure modes 20%, testing 15%, design judgment 15%, delivery 10%. These are made-up mock weights, **not** Swarm Aero's real rubric.

**This repository is a simulation, not the actual interview prompt.**


---

## Additional practice: Command Queue (Exercise 2)

A second, independent 120-minute mock assessment is available in [EXERCISE_2.md](EXERCISE_2.md). It adds a command-delivery queue with starter code, intentionally failing tests, idempotency, prioritization, acknowledgements and concurrency. The original fleet telemetry challenge remains unchanged. Start with the new exercise instructions and record decisions in [EXERCISE_2_DESIGN_NOTES.md](EXERCISE_2_DESIGN_NOTES.md).
