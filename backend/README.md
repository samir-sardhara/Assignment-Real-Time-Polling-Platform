# Real-Time Polling Backend

Backend-only Spring Boot service implementing organizer auth, session and questions, public voting with async processing, and real-time results via WebSocket.

## Run locally

1. Create MySQL DB:
```sql
CREATE DATABASE rtpoll CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```
2. Update `src/main/resources/application.properties` with your MySQL credentials and a strong `app.jwt.secret` (base64-encoded preferred).
3. Build and run:
```bash
./mvnw spring-boot:run
```

## APIs

- POST `/api/auth/register` { email, password } -> { token }
- POST `/api/auth/login` { email, password } -> { token }
- POST `/api/organizer/sessions?title=...` (Bearer token)
- POST `/api/organizer/sessions/{id}/start` (Bearer)
- POST `/api/organizer/sessions/{id}/stop` (Bearer)
- POST `/api/organizer/sessions/{id}/questions?text=...` body: ["Option 1", "Option 2"] (Bearer)
- GET `/api/public/sessions/{joinCode}` -> session with questions/options
- POST `/api/public/sessions/{joinCode}/vote` body: { participantId, answers: { questionId: optionId } } -> 202 Accepted
- GET `/api/results/sessions/{joinCode}` -> aggregated results

## Real-time results

Connect via STOMP/WebSocket to `/ws`, subscribe to `/topic/results.{joinCode}` to receive result updates on each vote.

## Abuse prevention

- One vote per participant per session enforced by `votes` unique index on `(session_id, participant_id)` and pre-check.
- `participantId` is provided by the client (e.g., device fingerprint or anonymous cookie). For stronger guarantees, pair with IP rate-limit and server-issued anonymous token per join.
- Votes are accepted immediately (202) and processed asynchronously to protect DB under load.

## Scaling notes

- Increment counts in DB with optimistic strategy; for very high load, use Redis atomic counters and periodic flush.
- Async processing with `@Async`; can be replaced with a message queue in production.

