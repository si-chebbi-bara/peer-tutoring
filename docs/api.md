# REST API

Base URL: `http://localhost:8080/peer-tutoring/api`
All bodies are JSON. Authentication uses the same login session as the web app (log in at `/login` first; the `JSESSIONID` cookie is sent automatically).
Write requests must use `Content-Type: application/json` (this replaces the form CSRF token: another site cannot send a cross-origin JSON request without CORS permission).

Errors always look like `{"message": "..."}`.

| Code | When |
|---|---|
| 200 | OK (read or status change) |
| 201 | Created (session request, review) |
| 400 | Invalid input (bad date, rating outside 1–5, invalid transition, missing body) |
| 401 | Not logged in |
| 403 | Logged in but wrong role (tutor requests a session, tutor reviews) |
| 404 | Tutor or session not found, **or you are not a participant** of that session |
| 409 | Conflict: session changed by someone else at the same time, or review already exists |
| 415 | Write request that is not JSON |

## 1. GET /api/tutors?subjectId={id}&day={DAY}
Approved tutors teaching the subject; `day` optional (`MONDAY`…`SUNDAY`).
```
GET /api/tutors?subjectId=4&day=MONDAY
200 [{"id":1,"name":"Tutor T","bio":"Test","hourlyRate":20.00,"subjects":["English"]}]
```
400 if subjectId is missing or unknown.

## 2. GET /api/tutors/{id}
```
GET /api/tutors/1
200 {"id":1,"name":"Tutor T","bio":"Test","hourlyRate":20.00,"subjects":["English"]}
404 {"message":"Tutor not found."}
```

## 3. POST /api/sessions  (student)
```
POST /api/sessions
{"tutorId":1,"subjectId":4,"date":"2026-12-28","start":"10:00","end":"11:00"}
201 {"id":1,"date":"2026-12-28","start":"10:00:00","end":"11:00:00","tutorName":"Tutor T","studentName":"Student A","subject":"English","status":"REQUESTED"}
```
400 outside availability / overlap / past date, 403 if caller is not a student, 404 unknown tutor.

## 4. PATCH /api/sessions/{id}/status  (participant)
Body `{"action":"accept" | "decline" | "complete" | "cancel"}`. Tutor: accept, decline, complete. Both: cancel.
```
PATCH /api/sessions/1/status
{"action":"accept"}
200 {... "status":"ACCEPTED"}
```
400 invalid transition, 404 not a participant, 409 concurrent change.

## 5. POST /api/sessions/{id}/review  (the session's student)
```
POST /api/sessions/1/review
{"rating":5,"comment":"Great"}
201 {"id":1,"sessionId":1,"rating":5,"comment":"Great"}
```
400 not COMPLETED or bad rating, 403 caller is the tutor, 404 not a participant, 409 already reviewed.
