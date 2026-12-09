# Design notes

## Runtime data flow
Spring MVC deserializes telemetry JSON and validates the request before invoking FleetService. Invalid requests return HTTP 400. The service compares the incoming sequence with the latest state for that vehicle and returns whether the update was accepted.

## Ordering and concurrency
ConcurrentHashMap.compute performs comparison and replacement atomically for a vehicle key. Equal or lower sequences preserve the existing immutable state, including receipt time. Different vehicle keys do not require a single global lock. The result is captured locally for each request.

## Connectivity
The injected Clock supplies server receipt time, independent of vehicle-reported observedAt. Accepted updates preserve a nondecreasing receipt timestamp. A vehicle is online through 30 seconds after receipt. Summary counts are derived from one collected list so total equals online plus stale, although concurrent changes mean the list is not a globally atomic snapshot.

## Failure modes and scale
State is intentionally in memory and disappears on restart. Storage grows with distinct vehicle IDs; stale entries are retained per requirements. Vehicle listings are sorted by ID for predictable output. Multiple replicas would need shared state with atomic conditional updates, or consistent routing by vehicle ID. A production system would also need retention, authentication, monitoring, and a policy for sequence resets.

## AI review
This implementation was generated with AI assistance. Before presenting it, independently run the tests and review the atomic update, validation and clock boundary behavior. Record your own accepted or rejected AI suggestions here.
