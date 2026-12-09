# Command queue — design notes

Answer in your own words after implementation.

1. What data structures do you use for commands and per-vehicle ordering?
2. Which operations must be atomic to prevent duplicate dispatch?
3. What happens if an HTTP client resends a POST after a timeout?
4. What happens when the vehicle polls repeatedly without acknowledging?
5. Can two requests to different vehicles proceed independently?
6. What state disappears after a process restart?
7. What changes would you make before using this in production across multiple instances?
8. What AI suggestion, if any, did you improve, reject, or verify independently?

Keep it concise (roughly 200–400 words).
