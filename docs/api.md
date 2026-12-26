# REST API

Base URL: `http://localhost:8080/peer-tutoring/api`
All bodies are JSON. Every endpoint needs a login: authentication uses the same login session as the web app (log in at `/login` first; the `JSESSIONID` cookie is sent automatically). Without it you get 401.
A runnable request collection is in [`docs/api.http`](api.http) (IntelliJ HTTP Client).
Write requests with a body (POST, PUT, PATCH) must use `Content-Type: application/json` (this replaces the form CSRF token: another site cannot send a cross-origin JSON request without CORS permission). DELETE has no body; it is safe because an HTML form cannot send DELETE and a cross-site script needs CORS permission.

Errors always look like `{"message": "..."}`. Input errors also list each field:
```
400 {"message":"Please fix the fields below.","errors":{"rating":"Rating must be from 1 to 5."}}
```

A URL that matches no endpoint (for example a non-numeric id) gives a 404 with an empty body.

| Code | When |
|---|---|
| 200 | OK (read or status change) |
| 201 | Created (session request, review) |
| 204 | No content (availability slot deleted) |
| 400 | Invalid input (bad date, rating outside 1–5, invalid transition, missing body, malformed JSON) |
| 401 | Not logged in |
| 403 | Logged in but wrong role (tutor requests a session, tutor reviews) |
| 404 | Tutor, session or slot not found, **or it is not yours** (not a participant / not your slot) |
| 409 | Conflict: tutor already booked at that time, session changed by someone else at the same time, or review already exists |
| 415 | Write request that is not JSON |

## 1. GET /api/tutors?subjectId={id}&day={DAY}  or  ?subject={name}
Approved tutors teaching the subject; `day` optional (`MONDAY`…`SUNDAY`).
`subject` matches the start of a subject name, case-insensitive (`?subject=math` finds Mathematics). `subjectId` wins if both are given.
```
GET /api/tutors?subjectId=4&day=MONDAY
GET /api/tutors?subject=eng
200 [{"id":1,"name":"Tutor T","bio":"Test","hourlyRate":20.00,"subjects":["English"]}]
```
400 if both subject parameters are missing, or the subject is unknown.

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
400 bad fields / outside availability / past date, 403 if caller is not a student, 404 unknown tutor, 409 tutor already booked.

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

## 6. GET /api/availability  (tutor)
The logged-in tutor's own weekly slots.
```
GET /api/availability
200 [{"id":1,"day":"MONDAY","start":"09:00:00","end":"17:00:00"}]
```

## 7. DELETE /api/availability/{id}  (the slot's tutor)
```
DELETE /api/availability/1
204 (no body)
```
404 if the slot does not exist **or belongs to another tutor**.
