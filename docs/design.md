# System design: Peer Tutoring Marketplace

Jakarta EE 11 web application. Students find approved tutors, book sessions, and review them after the session.
This note explains **how the system is built and why**. Details are in the linked docs:
`docs/api.md` (REST), `docs/security.md` (threats and tests), `docs/postgres-setup.md` (production database).

---

## 0. The problem, user stories and risks

**Problem.** Students advertise tutoring in WhatsApp groups, and it is hard to know who is reliable. The app gives them one place to find an approved tutor, book a session and leave an honest review.

**User stories**
1. As a student, I search tutors by subject and day, so I find someone who is free when I am.
2. As a student, I request a session inside a tutor's weekly slot and see its status.
3. As a student, I cancel a session I no longer need.
4. As a student, I review a session after it is completed, so others know what to expect.
5. As a tutor, I publish my subjects, hourly rate and weekly availability.
6. As a tutor, I accept, decline and complete the requests sent to me.
7. As an admin, I approve tutor profiles before students can see them.
8. As a participant, I am sure nobody else can see or change my sessions.

**Hard part:** ownership and visibility (story 8). See sections 5 and 7.

**Two biggest risks**
| Risk | Answer |
|---|---|
| One forgotten path lets a stranger read or change a session (IDOR) | one method, `assertParticipant`, used by every web and REST path, and tested with three users |
| Two people act at the same moment (double booking, accept against cancel) | tutor row lock for bookings, `@Version` for status changes, both tested |

---

## 1. Actors and what they can do

| Role | Can do |
|---|---|
| **Student** | register, search tutors by subject and day, request a session, cancel it, review it after it's COMPLETED |
| **Tutor** | register, edit profile (bio, hourly rate, subjects), manage weekly availability slots, accept, decline, complete or cancel their sessions |
| **Admin** | approve tutor profiles. Created at startup from server settings and never self-registered. |

Unapproved tutors are invisible to students. Nobody can see or change a session they don't take part in.

---

## 2. Architecture: layers

```mermaid
flowchart TB
    Browser["Browser<br/>(JSP pages + forms)"]
    Client["API client<br/>(JSON, docs/api.http)"]

    subgraph WildFly["WildFly 41 (Jakarta EE 11)"]
        subgraph Web["Web layer"]
            F["Filters<br/>AuthFilter (login + role)<br/>CsrfFilter (token / JSON only)"]
            S["Servlets (controllers)<br/>/dashboard /student/* /tutor/* /admin/* /sessions/action"]
            J["JSP + JSTL views<br/>WEB-INF/views, c:out everywhere"]
            R["JAX-RS resources /api<br/>SessionResource, TutorResource, AvailabilityResource<br/>+ ValidationExceptionMapper"]
        end
        subgraph Biz["Business layer"]
            EJB["@Stateless EJB services<br/>AuthService, SessionService, ReviewService,<br/>TutorProfileService, AvailabilityService, SubjectService"]
            CDI["CDI beans<br/>RatingService (@ApplicationScoped, @Transactional)<br/>InputChecker (Bean Validation)<br/>SearchMemory (@SessionScoped)"]
            Seed["AdminSeeder<br/>@Singleton @Startup"]
        end
        subgraph Data["Persistence layer"]
            Repo["Repositories (@Stateless)<br/>the only classes with an EntityManager"]
            JPA["JPA / Hibernate 7<br/>entities + persistence.xml (peerTutoringPU)"]
        end
    end

    DB[("Database<br/>H2 in memory (dev)<br/>PostgreSQL 17 (prod)")]

    Browser --> F --> S --> EJB
    S --> J
    Client --> F --> R --> EJB
    EJB --> CDI
    EJB --> Repo --> JPA --> DB
    Seed --> Repo
```

**Rules between layers:**
1. **Controllers are thin.** Servlets and REST resources read the request, take the user id **from the HTTP session**, call one service method, and then render a JSP or return a DTO. They have no business rules and no `EntityManager`.
2. **All business rules live in the services.** That covers booking rules, the status flow, ownership checks and role checks. The web pages and the REST API call the **same** service methods, so the two can't disagree. For example, the IDOR check is written once in `assertParticipant`.
3. **Only repositories talk to the database**, always through JPQL with named parameters.
4. **REST returns DTO records** (`SessionDto`, `TutorDto`, ...), never entities. That means no lazy-loading surprises and no leaked fields such as `passwordHash`.
5. **Errors are typed exceptions.** `ValidationException` (400) and its subclasses `NotFoundException` (404), `ForbiddenException` (403), `ConflictException` (409) and `FieldErrorsException` (400 + field map). Servlets show the message on the page, and the REST mapper turns it into JSON. They are `@ApplicationException(rollback = true)`, so the transaction is rolled back.

---

## 3. Data model

```mermaid
erDiagram
    USERS ||--o| TUTOR_PROFILE : "has (if TUTOR)"
    TUTOR_PROFILE }o--o{ SUBJECT : "teaches (tutor_subject)"
    TUTOR_PROFILE ||--o{ AVAILABILITY : "weekly slots"
    USERS ||--o{ TUTORING_SESSION : "books (student)"
    TUTOR_PROFILE ||--o{ TUTORING_SESSION : "gives"
    SUBJECT ||--o{ TUTORING_SESSION : "about"
    TUTORING_SESSION ||--o| REVIEW : "reviewed once"

    USERS {
        bigint id PK
        varchar email UK
        varchar passwordHash "BCrypt"
        varchar fullName
        varchar role "STUDENT | TUTOR | ADMIN"
    }
    TUTOR_PROFILE {
        bigint id PK
        bigint user_id FK,UK
        varchar bio
        decimal hourlyRate
        boolean approved
    }
    SUBJECT {
        bigint id PK
        varchar name UK
    }
    AVAILABILITY {
        bigint id PK
        bigint tutor_profile_id FK
        varchar dayOfWeek
        time startTime
        time endTime
    }
    TUTORING_SESSION {
        bigint id PK
        bigint student_id FK
        bigint tutor_profile_id FK
        bigint subject_id FK
        date sessionDate
        time startTime
        time endTime
        varchar status
        bigint version "optimistic lock"
    }
    REVIEW {
        bigint id PK
        bigint session_id FK,UK
        int rating "1-5"
        varchar comment
    }
```

**Design choices:**
- **TutorProfile is separate from User.** Only tutors need bio, rate, subjects and approval. The one-to-one link has a unique `user_id`.
- **Availability is a weekly pattern** (day + start/end). A session is a dated booking that must fit inside a slot.
- **Review hangs on the session, not on the tutor.** `UNIQUE(session_id)` gives "one review per session" in the database itself. The tutor's rating is computed with `AVG()` and never stored, so it can't go stale.
- **`@Version` on TutoringSession** gives optimistic locking (section 6).
- Enums are stored as **STRING**, so adding a value never shifts the meaning of existing rows.

---

## 4. Session life cycle

```mermaid
stateDiagram-v2
    [*] --> REQUESTED : student books (inside a slot, no clash)
    REQUESTED --> ACCEPTED : tutor accepts
    REQUESTED --> DECLINED : tutor declines
    REQUESTED --> CANCELLED : student or tutor cancels
    ACCEPTED --> COMPLETED : tutor completes
    ACCEPTED --> CANCELLED : student or tutor cancels
    COMPLETED --> [*] : student may review once
    DECLINED --> [*]
    CANCELLED --> [*]
```

`SessionService.changeStatus` is the only place that changes `status`. Any other move gives 400 ("You can't accept a session that is COMPLETED."). Only REQUESTED and ACCEPTED sessions block the tutor's time.

---

## 5. Main flow: a student books a session

```mermaid
sequenceDiagram
    actor A as Student A
    participant AF as AuthFilter
    participant CF as CsrfFilter
    participant SR as SessionResource / StudentRequestServlet
    participant IC as InputChecker
    participant SS as SessionService (@Stateless, JTA)
    participant REP as SessionRepository
    participant DB as Database

    A->>AF: POST /api/sessions (JSON, cookie)
    AF->>AF: logged in? role STUDENT?  (else 401 / 403)
    AF->>CF: next
    CF->>CF: Content-Type is JSON? (else 415)
    CF->>SR: next
    SR->>IC: check(SessionRequest)  (else 400 + field errors)
    SR->>SS: request(userId from HTTP session, tutorId, subject, date, times)
    SS->>SS: student? tutor approved? teaches subject? future date? start before end? inside a slot?
    SS->>REP: lockForBooking(tutor)  (SELECT ... FOR UPDATE)
    SS->>REP: countOverlapping(tutor, date, start, end)
    REP->>DB: SELECT COUNT ... WHERE status IN (REQUESTED, ACCEPTED) AND overlap
    alt clash
        SS-->>SR: ConflictException -> 409
    else free
        SS->>REP: save(session)  -> status REQUESTED
        SS-->>SR: SessionDto -> 201 Created
    end
```

**Ownership on every later action.** Accept, cancel and review all start with
`assertParticipant(sessionId, userId)`: load the session, then check that the user is its student or its tutor's user.
If not, the result is **404 "Session not found."**, the same answer as for an id that doesn't exist (section 7).

---

## 6. Transactions and concurrency

| Mechanism | Where | Why |
|---|---|---|
| Container-managed JTA transactions | every `@Stateless` service method (default `REQUIRED`) | one business operation = one transaction; an exception rolls it all back |
| `@Transactional(REQUIRED)` on a CDI bean | `RatingService` | shows the CDI way of getting the same behaviour without an EJB |
| Optimistic locking (`@Version`) | `TutoringSession` | if the tutor accepts while the student cancels, the second write fails → 409 "Someone else just changed this session." No database locks are held while users think. |
| Tutor row lock (`PESSIMISTIC_WRITE`), then overlap check → 409 | `SessionService.request` → `TutorProfileRepository.lockForBooking` | two bookings can't take the same tutor time. Without the lock, two simultaneous requests could both count 0 clashes and both save. |
| `UNIQUE(session_id)` | `review` table | the database is the last line of defence against double reviews |

**Status changes use optimistic locking**, because conflicts are rare and web users hold data for seconds or minutes. Row locks for that long would block other users.
**Booking uses a short pessimistic lock**, because the clash is with a row that doesn't exist yet, so there is nothing to put a version on. The lock lasts only for one short transaction.

---

## 7. Security design (summary)

Full table in `docs/security.md`. The key ideas:
1. **Identity comes from the server session only.** The user id is never read from a form field, URL or JSON.
2. **Two gates.** `AuthFilter` checks the role by URL area, and the services check the role and ownership again (defence in depth).
3. **404, not 403, for other people's data.** It hides whether the session exists, so ids can't be probed.
4. **CSRF:** a session token in every form. The API takes only JSON for POST, PUT and PATCH (415 otherwise).
5. **Passwords:** BCrypt cost 12. Login gives the same message for an unknown email and a wrong password, and `changeSessionId()` runs after login.
6. **Output:** `c:out` everywhere (XSS). **Input:** Bean Validation plus service rules. **Queries:** named parameters only.
7. **Secrets** live in server settings and environment variables, never in Git.

---

## 8. Environments and deployment

```mermaid
flowchart LR
    subgraph Dev["Development (IntelliJ)"]
        D1["mvn package<br/>(default profile)"] --> D2["WildFly ExampleDS<br/>H2 in memory"]
        D2 --> D3["create-drop + import.sql<br/>(5 subjects, fresh each deploy)"]
    end
    subgraph Prod["Production"]
        P1["mvn package -Pprod"] --> P2["WildFly PeerTutoringDS<br/>PostgreSQL 17"]
        P2 --> P3["validate only<br/>schema from docs/db/schema-postgres.sql"]
        P4["DB_USER / DB_PASSWORD<br/>(environment)"] -.-> P2
    end
```

- **One `persistence.xml` for both.** Maven resource filtering fills in `${db.datasource}`, `${db.schema}` and `${db.showSql}` from `pom.xml` (default properties or the `prod` profile).
- In production Hibernate only **validates** the schema and never changes it. Schema changes are explicit SQL scripts, which is safer than `update`.
- The WAR holds no connection details, only the JNDI name. WildFly owns the connection pool and reads the credentials from the environment.
- Verified on 2026-12-26: the prod WAR deployed outside the IDE, and the data survived a server restart.

---

## 9. Jakarta EE features used, and why

| Feature | Used for |
|---|---|
| Servlets + Filters | page controllers; login/role and CSRF checks in one place |
| JSP + JSTL | server-rendered pages, PRG pattern (POST → redirect → GET) |
| EJB `@Stateless` | services and repositories: pooled, transactional by default |
| EJB `@Singleton @Startup` | `AdminSeeder` runs once at deploy |
| CDI (`@Inject`, `@ApplicationScoped`, `@SessionScoped`, `@Transactional`) | wiring; `SearchMemory` remembers the student's last search |
| JPA / Hibernate | entities, relations, JPQL, `@Version` |
| Bean Validation | annotations on DTOs, checked by `InputChecker` |
| JAX-RS + JSON-B | REST API with DTO records and an `ExceptionMapper` |

---

## 10. Testing

`mvn test` runs 53 automated tests (no server needed):
- **unit tests** (JUnit 5 + Mockito) for the services, including ownership, the status flow and the booking rules
- an **integration test** with real Hibernate on H2, covering the queries, the unique review, the `@Version` conflict and two simultaneous bookings
- **REST mapper tests** for the 400/403/404/409 JSON answers and for malformed JSON

The live checks are a 3-user ownership test (`docs/ownership-checklist.md`) and `docs/api.http`.

---

## 11. Limits and next steps

- No pagination on search results (fine for a small catalogue).
- No login rate limiting, email verification or password reset.
- Time zones: dates and times are stored as local values for a single-city marketplace.
- Possible next steps: notifications (email when a session is accepted), tutor calendar view, and the student's own session history in the REST API.
