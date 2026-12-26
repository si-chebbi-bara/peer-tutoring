# Security review: Peer Tutoring Marketplace

Reviewed on 2026-12-26 (Step D). Each threat lists **what protects us**, **where it is in the code**, and **how it is tested**.
Test classes are in `src/test/java` (run `mvn test`). "Live" means checked by hand in the browser (see `docs/ownership-checklist.md` and `docs/api.http`).

## 1. Broken access control / IDOR (the main risk of this project)

| Threat | Protection | Code | Tested |
|---|---|---|---|
| Student B opens or changes student A's session by changing the id in the URL or JSON | Every session action goes through `SessionService.assertParticipant(sessionId, userId)`. The user id comes from the HTTP session, never from the request. Non-participants get **404 "Session not found."**, the same as a missing id, so they can't even learn that it exists. | `SessionService`, `ReviewService`, `SessionResource`, `SessionActionServlet` | `SessionServiceTest` (4 ownership tests), live 3-user test |
| Tutor T2 deletes tutor T's availability slot | `AvailabilityService.deleteSlot` checks `slot.tutorProfile.user.id == userId` and returns 404 if not | `AvailabilityService` | `AvailabilityServiceTest.otherTutorCannotDeleteTheSlot`, live API test |
| Student reviews a session that isn't theirs, or the tutor reviews themselves | `assertParticipant` first, then "only the student" → 403 | `ReviewService.sessionToReview` | `ReviewServiceTest` |
| Wrong role opens another role's pages | `AuthFilter` maps `/student/*`, `/tutor/*`, `/admin/*` to roles → 403. The services check the role again (defence in depth). | `AuthFilter`, `SessionService.request`, `TutorProfileService.approve` | `SessionServiceTest.tutorCannotBookASession`, live |
| Not logged in | `AuthFilter`: pages redirect to `/login`, `/api/*` returns **401 JSON** | `AuthFilter` | live |
| Self-registering as admin | `AuthService.register` accepts only STUDENT or TUTOR. The admin is created by `AdminSeeder` from server settings. | `AuthService`, `AdminSeeder` | `AuthServiceTest.nobodyCanRegisterAsAdmin` |
| A student accepts their own request | The status flow allows accept, decline and complete only for the tutor of that session | `SessionService.changeStatus` | `SessionServiceTest.studentCannotAcceptHisOwnRequest` |

## 2. Authentication and sessions

| Threat | Protection | Code | Tested |
|---|---|---|---|
| Stolen database → readable passwords | BCrypt hash with cost 12 and a random salt per user. The plain password is never stored. | `AuthService.register` | `AuthServiceTest.passwordIsStoredAsBcryptHash...` |
| Finding out which emails exist (user enumeration) | Login gives the same message for an unknown email and a wrong password | `AuthService.login`, `LoginServlet` | `AuthServiceTest.wrongPasswordAndUnknownEmailBothReturnNull` |
| Session fixation | `request.changeSessionId()` right after a successful login | `LoginServlet` | live |
| Logout leaves the session alive | Logout is a POST (with CSRF token) that calls `session.invalidate()` | `LogoutServlet` | live |
| Session cookie stolen by JavaScript, or session id put in URLs | `web.xml`: `http-only=true`, `tracking-mode=COOKIE`, 30-minute timeout. In production behind HTTPS, add `secure=true`. | `web.xml` | live (DevTools → Cookies) |

## 3. Cross-Site Request Forgery (CSRF)

- `CsrfFilter` creates a random token (`SecureRandom`, 32 bytes) per session. Every form sends it as `_csrf`, and it is compared in constant time (`MessageDigest.isEqual`). A missing or wrong token gives 403.
- `/api` POST, PUT and PATCH must be `application/json`, otherwise **415**. A cross-site HTML form can't send JSON, and a cross-site `fetch` with JSON (or with DELETE) needs a CORS preflight, which the app never allows. Tested live: missing or bad token → 403; form body to the API → 415.

## 4. Injection

- **SQL / JPQL injection:** every query uses named parameters (`:email`, `:userId`...). No user text is ever concatenated into JPQL. `TutorProfileRepository.searchApproved` adds only a fixed piece of JPQL text when a day filter is used. The value itself is still a parameter. Tested: `RepositoryIntegrationTest` runs the real queries on H2.
- **XSS:** every value printed in a JSP goes through `<c:out>`, which escapes HTML, and there are no scriptlets. Tested live: a name `<script>alert(1)</script>` is shown as text.

## 5. Input validation

- Bean Validation annotations on the DTOs (`RegisterForm`, `SessionRequest`, `ReviewRequest`, `StatusRequest`) are checked by `InputChecker`, which returns a 400 with a field → message map. The services re-check the business rules (dates in the future, start before end, inside the tutor's slot, rating 1–5, comment ≤ 1000).
- Malformed JSON, or a wrong type such as `"tutorId": "abc"`, gets a 400 from `InvalidJsonMapper` without the parser's internal message.
- Tested: `InvalidJsonMapperTest`, `InputCheckerTest`, `SessionServiceTest` (booking rules), `ReviewServiceTest`, `ValidationExceptionMapperTest` (400/403/404/409 as JSON).

## 6. Data integrity and concurrency

| Threat | Protection | Tested |
|---|---|---|
| Two bookings for the same tutor and time, even at the same moment | `lockForBooking` locks the tutor's row (`SELECT ... FOR UPDATE`), then `countOverlapping` runs (only REQUESTED/ACCEPTED count) → 409 | `SessionServiceTest.tutorIsLockedBeforeTheOverlapCheck`, `RepositoryIntegrationTest.secondBookingWaitsForTheFirstAndThenSeesIt`, live: 8 simultaneous requests × 20 rounds, always one booking |
| Tutor accepts while the student cancels at the same moment | `@Version` on `TutoringSession` (optimistic locking). The second write fails → 409 "Someone else just changed this session." | `RepositoryIntegrationTest.versionStopsTwoPeopleChangingTheSameSessionAtOnce`, live parallel test |
| Two reviews for one session | Service check + `UNIQUE(session_id)` in the database → 409 | `ReviewServiceTest.secondReviewIsAConflict`, `RepositoryIntegrationTest.secondReview...` |

## 7. Errors, secrets and configuration

- **No stack traces to users:** `web.xml` sends 403/404/409/500 and every `Throwable` to `error.jsp`. The REST layer returns a JSON `ErrorDto`. Tested live: `/nope` → friendly 404.
- **No secrets in Git:** the admin credentials come from `-Dadmin.email/-Dadmin.password` or `ADMIN_EMAIL/ADMIN_PASSWORD`. The database user and password are `${env.DB_USER}/${env.DB_PASSWORD}` in WildFly's datasource. `.gitignore` excludes `.env`, `*.mv.db` and IDE files. The repo only has obviously fake test accounts (`@test.com`).
- **Production database:** the `prod` profile uses `validate`, so Hibernate never changes the PostgreSQL schema. The schema comes from `docs/db/schema-postgres.sql`. The app's database user owns only its own database and is not a superuser.

## 8. Known limits (accepted for a student project)

- No login rate limiting or account lockout. A real deployment would add it, or put it in a reverse proxy.
- HTTPS is not configured locally. Production must run behind TLS and set `secure=true` on the cookie.
- No password reset or email verification.
- The admin account is created once from the startup settings. Changing `ADMIN_PASSWORD` later doesn't change an existing admin.
