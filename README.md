# PeerTutor: Peer Tutoring Marketplace

Jakarta EE 11 individual project (project 7), by Bara Chebbi.

PeerTutor helps students find a reliable tutor. Tutors publish a profile with their subjects, hourly rate and weekly availability, and an admin approves it. Students search by subject and day, then request a session inside one of the tutor's free slots. The tutor accepts or declines, and marks the session as completed afterwards. Only then can the student leave one review, and nobody except the two participants can see or change a session.

**Stack:** Java 21, Jakarta EE 11 (Servlets, JSP/JSTL, EJB, CDI, JPA, JAX-RS, Bean Validation), WildFly 41, Maven, H2 for development, PostgreSQL for production.

| Document | Content |
|---|---|
| [docs/api.md](docs/api.md) | REST API contract. Runnable requests: [docs/api.http](docs/api.http) |
| [docs/erd.md](docs/erd.md) | entities and relationships |
| [docs/security.md](docs/security.md) | where each check happens and what it protects |
| [docs/design.md](docs/design.md) | user stories, architecture, status flow, transactions, risks |
| [docs/ownership-checklist.md](docs/ownership-checklist.md) | every path to a session, and the three-user test |
| [docs/postgres-setup.md](docs/postgres-setup.md) | PostgreSQL setup in detail, for Windows |
| [PRODUCTION_CHECKLIST.md](PRODUCTION_CHECKLIST.md) | production checks and their evidence |
| [AI_USAGE.md](AI_USAGE.md) | how AI was used |

## Roles

| Role | Can do |
|---|---|
| Student | search approved tutors, request a session, cancel it, review it once it is completed |
| Tutor | edit their profile, manage weekly slots, accept, decline, complete or cancel their own sessions |
| Admin | approve tutor profiles. An admin cannot see private sessions. |

## Run in development (H2)

You need **JDK 21 or newer** and **WildFly 41** ([download](https://www.wildfly.org/downloads/), then unzip it anywhere). You also need **Maven 3.9**, or IntelliJ IDEA, which includes it. No database to install: WildFly comes with H2.

1. Get the code:
   ```
   git clone https://github.com/si-chebbi-bara/peer-tutoring.git
   cd peer-tutoring
   ```
2. Build. This also runs the tests:
   ```
   mvn clean package
   ```
   If `mvn` is not installed, open the project in IntelliJ and use Maven panel → Lifecycle → `clean`, then `package`. The result is `target/peer-tutoring.war`.
3. Copy `target/peer-tutoring.war` into WildFly's `standalone/deployments` folder.
4. Start WildFly with the test admin account in the environment.

   Windows (Command Prompt), from the WildFly folder:
   ```
   set ADMIN_EMAIL=admin@test.com
   set ADMIN_PASSWORD=Admin123!
   bin\standalone.bat
   ```
   Linux or macOS:
   ```
   export ADMIN_EMAIL=admin@test.com
   export ADMIN_PASSWORD='Admin123!'
   bin/standalone.sh
   ```
5. Wait for `Deployed "peer-tutoring.war"` in the log and open <http://localhost:8080/peer-tutoring/login>.

The development database is in memory. Every restart or redeploy starts again with five subjects and the admin.

**In IntelliJ:** use a WildFly run configuration with the artifact `peer-tutoring:war exploded`, and put `-Dadmin.email=admin@test.com -Dadmin.password=Admin123!` in VM options. IntelliJ runs whatever was built last in `target/`, so rebuild without the `prod` profile before pressing Run.

### Test accounts

These are test credentials only. The admin is created at startup from the settings above. Create the others on `/register`, because the development database starts empty.

| Role | Email | Password | How |
|---|---|---|---|
| Admin | `admin@test.com` | `Admin123!` | created at startup |
| Tutor | `t@test.com` | `Tutor123!` | register as Tutor |
| Student A | `a@test.com` | `Student123!` | register as Student |
| Student B | `b@test.com` | `Student123!` | register as Student |

### Five-minute tour

1. Register the tutor, log in, save a profile with a subject, and add a weekly slot.
2. Log in as the admin and approve the tutor.
3. Register student A, find the tutor under **Find a tutor**, and request a session on a day that matches the slot.
4. As the tutor, accept the session, then complete it.
5. As student A, leave a review. The rating appears on the tutor's dashboard.
6. As student B, open `/student/review?sessionId=1`. The answer is "Session not found.", because student B is not a participant.

## Run in production (PostgreSQL)

The same code is built with the `prod` Maven profile. [docs/postgres-setup.md](docs/postgres-setup.md) has the Windows version of each step, with expected output and fixes for common errors.

1. In `psql`, as the `postgres` superuser, create the user and the database:
   ```sql
   CREATE USER peertutor WITH PASSWORD 'choose-a-password';
   CREATE DATABASE peertutor OWNER peertutor;
   ```
2. Create the tables once:
   ```
   psql -h localhost -U peertutor -d peertutor -f docs/db/schema-postgres.sql
   ```
3. Download the [PostgreSQL JDBC driver](https://jdbc.postgresql.org/download/) and write its full path on the `module add` line of `docs/wildfly-postgres.cli`.
4. Set `DB_USER`, `DB_PASSWORD`, `ADMIN_EMAIL` and `ADMIN_PASSWORD` as environment variables, then start WildFly from that same terminal, outside the IDE.
5. With WildFly running, add the datasource once. On Windows use `jboss-cli.bat`:
   ```
   <wildfly>/bin/jboss-cli.sh --connect --file=docs/wildfly-postgres.cli
   ```
   It ends with `"result" => [true]`, which means the connection works.
6. Build and deploy:
   ```
   mvn clean package -Pprod
   ```
   Copy `target/peer-tutoring.war` into `standalone/deployments`.

| | Development | Production (`-Pprod`) |
|---|---|---|
| Datasource | `java:jboss/datasources/ExampleDS` (H2) | `java:jboss/datasources/PeerTutoringDS` (PostgreSQL) |
| `hibernate.hbm2ddl.auto` | `create-drop` + `import.sql` | `validate` |
| Credentials | none needed | environment variables read by WildFly |

There is one `persistence.xml`. Maven fills in these values from `pom.xml` at build time.

## Run the tests

```
mvn test
```

53 tests run without a server. Reports are written to `target/surefire-reports`.

| Test class | What it protects |
|---|---|
| `SessionServiceTest` | only participants reach a session, only legal status changes pass, and the booking rules hold |
| `ReviewServiceTest` | only the session's student can review, once, after completion |
| `AuthServiceTest` | passwords are stored as BCrypt hashes, and nobody can register as admin |
| `AvailabilityServiceTest` | slots cannot overlap, and a tutor cannot delete another tutor's slot |
| `InputCheckerTest` | invalid input gives one message per field |
| `ValidationExceptionMapperTest` | each business error becomes the right HTTP status and JSON body |
| `InvalidJsonMapperTest` | malformed JSON gives a 400 without internal details |
| `RepositoryIntegrationTest` | the real queries, the unique review, `@Version` and the booking lock work on H2 |

## How a request travels

```
Browser or API client
   |
   v
AuthFilter        logged in? right role for this area?      -> /login, 401 or 403
   v
CsrfFilter        form token valid? API body is JSON?       -> 403 or 415
   v
Servlet or JAX-RS resource     reads input, takes the user id from the HTTP session
   v
Service (@Stateless)           business rules, assertParticipant, one transaction
   v
Repository                     JPQL with named parameters, the only place with an EntityManager
   v
H2 or PostgreSQL

The answer goes back as a JSP page, a redirect after a successful POST, or a JSON DTO.
```

## Classes and scopes

| Class | Scope | Why |
|---|---|---|
| `AuthService`, `SessionService`, `ReviewService`, `TutorProfileService`, `AvailabilityService`, `SubjectService` | `@Stateless` | they keep no data between calls, and the container pools them and opens a transaction for each method |
| `*Repository` | `@Stateless` | same reason; they join the transaction of the calling service |
| `AdminSeeder` | `@Singleton @Startup` | must run exactly once, when the application starts |
| `RatingService` | `@ApplicationScoped`, method `@Transactional` | a stateless CDI bean; count and average are read in one declared transaction |
| `InputChecker` | `@ApplicationScoped` | one shared instance is enough, because the validator is thread-safe |
| `SearchMemory` | `@SessionScoped` | remembers the last search of one user, so each user needs their own copy |

## The hard part: ownership

A session is private to its student and its tutor. `SessionService.assertParticipant(sessionId, userId)` is the only way to load one session for reading or changing, and both the web pages and the REST API go through it. The user id always comes from the server-side HTTP session, never from the request.

A stranger gets **404**, the same answer as for a session that does not exist. A 403 would confirm that the id is real, and ids could then be guessed one by one.

**Concurrency** is handled in two ways:
- **Status changes** use optimistic locking (`@Version`). If the tutor accepts while the student cancels, the second change fails with 409. Conflicts are rare, so nobody has to wait.
- **Bookings** lock the tutor's row for one short transaction. The clash would be with a booking that does not exist yet, so there is no row to put a version on.

## API summary

All endpoints are under `/peer-tutoring/api` and need a login. The full contract is in [docs/api.md](docs/api.md).

| Method and path | Who | Success |
|---|---|---|
| `GET /tutors?subject=math&day=MONDAY` | any user | 200 |
| `GET /tutors/{id}` | any user | 200 |
| `POST /sessions` | student | 201 |
| `PATCH /sessions/{id}/status` | participant | 200 |
| `POST /sessions/{id}/review` | the session's student | 201 |
| `GET /availability` | tutor | 200 |
| `DELETE /availability/{id}` | the slot's tutor | 204 |

## Known limitations

- HTTPS is not configured. In production the application must run behind TLS, with `<secure>true</secure>` added to the cookie settings in `web.xml`.
- There is no limit on login attempts, no password reset and no email verification.
- Changing `ADMIN_PASSWORD` later does not change an admin that already exists.
- An approved tutor who edits their profile stays approved.
- Search results have no pages, and the list shows no ratings. A tutor sees their average on their own dashboard.
- Dates and times are local, so tutor and student are assumed to be in the same time zone.
- There are no email notifications and no payments. The hourly rate is only displayed.
- The REST layer is tested automatically at the error-mapping level. Full HTTP requests are checked with `docs/api.http`, not by `mvn test`.
