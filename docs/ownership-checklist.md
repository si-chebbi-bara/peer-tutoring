# Ownership checklist (Tasks 18–20)

Every read or change of ONE session goes through `SessionService.assertParticipant(sessionId, userId)`.
`userId` always comes from the HttpSession, never from the request.

| Path | Method | Who | Check | Result for a non-participant |
|---|---|---|---|---|
| /sessions/action | POST | student / tutor | changeStatus → assertParticipant | "Session not found." |
| /student/review | GET | student | ReviewService.sessionToReview → assertParticipant + is student | "Session not found." |
| /student/review | POST | student | ReviewService.create → same | "Session not found." |
| /student/sessions, /tutor/sessions, /dashboard | GET | own user | query filtered by session userId | only own rows |
| /api/sessions/{id}/status | PATCH | student / tutor | changeStatus → assertParticipant | 404 |
| /api/sessions/{id}/review | POST | student | ReviewService.create | 404 |

## Three-user test (Task 20)
Users: student A, student B, tutor T.

| # | Action | Expected |
|---|---|---|
| 1 | B opens My sessions | A's session is not listed |
| 2 | B edits the hidden id of own Cancel form to A's session id | "Session not found.", A's session unchanged |
| 3 | B opens /student/review?sessionId=<A's id> | "Session not found." |
| 4 | T opens /student/review?sessionId=<A's id> | 403 (AuthFilter, students only) |
| 5 | A cancels / reviews own session | works |

**Result:** passed in the browser on 2026-12-25. Repeated by script on 2026-12-26 against a clean WildFly 41 with PostgreSQL 16, with a second tutor added: accept, decline, complete, cancel and review all gave 404 to both outsiders on the REST side, and "Session not found." on the web side.
