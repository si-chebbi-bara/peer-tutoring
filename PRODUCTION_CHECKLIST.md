# Production checklist

Checked on 2026-12-26 on a freshly unzipped WildFly 41.0.1 with an empty PostgreSQL 16 database, on Linux. WildFly was started from a terminal. The `prod` WAR was also deployed on Windows with PostgreSQL 17.12 on 2026-12-25, before the last two fixes.

| Done | Check | Evidence |
|---|---|---|
| ✅ | Credentials come from the environment or the server, not from source | `docs/wildfly-postgres.cli` uses `${env.DB_USER}` and `${env.DB_PASSWORD}`; `AdminSeeder` reads `ADMIN_EMAIL` and `ADMIN_PASSWORD` |
| ✅ | The production persistence unit uses PostgreSQL, not H2 | `-Pprod` sets `java:jboss/datasources/PeerTutoringDS` (`pom.xml`, `persistence.xml`) |
| ✅ | `hbm2ddl.auto` is `validate` | `prod` profile in `pom.xml`; the schema comes from `docs/db/schema-postgres.sql` |
| ✅ | The WAR was deployed to a clean server and the main flow was exercised | register, approve, search, book, accept, complete, review, plus the three-user ownership test on web and API: 56 checks passed, no errors in the server log |
| ✅ | Session cookies are `HttpOnly` | `web.xml`; seen in the `Set-Cookie` header |
| ⬜ | `Secure` is set when served over HTTPS | **Not applicable yet:** no HTTPS here. Add `<secure>true</secure>` to `cookie-config` in `web.xml` when TLS is enabled |
| ✅ | Logout invalidates the session on the server | `LogoutServlet` calls `session.invalidate()`; the old cookie then gets 401 from the API |
| ✅ | BCrypt cost is at least 10 | cost 12 (`AuthService`, `AdminSeeder`); stored hashes start with `$2a$12$` |
| ✅ | Error pages do not expose stack traces | `error.jsp` for pages; `ValidationExceptionMapper` and `InvalidJsonMapper` for the API |
| ✅ | Default test accounts are documented, and changed for production | listed in `README.md`; none is created by the schema or the code. The production admin is whatever `ADMIN_EMAIL` and `ADMIN_PASSWORD` say, so choose a strong password |
| ✅ | Backup and restore steps are written down | below; both commands were run and the restored data matched |

## Backup and restore

Backup, safe while the application runs:
```
pg_dump -h localhost -U peertutor -d peertutor -F c -f peertutor.backup
```

Restore. Stop WildFly first, because this replaces the current tables:
```
pg_restore -h localhost -U peertutor -d peertutor --clean --if-exists --no-owner peertutor.backup
```

Take a backup before every deployment and keep a copy on another machine.

## Going back to the previous version

1. Copy the previous `peer-tutoring.war` over the current one in `standalone/deployments`.
2. If the schema changed too, restore the backup taken before the deployment.
