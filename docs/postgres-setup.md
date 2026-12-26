# Production database: PostgreSQL (R9, R10)

| | Development | Production |
|---|---|---|
| Database | H2 in memory (WildFly `ExampleDS`) | PostgreSQL 16+ |
| Build | `mvn clean package` | `mvn clean package -Pprod` |
| Datasource JNDI | `java:jboss/datasources/ExampleDS` | `java:jboss/datasources/PeerTutoringDS` |
| `hibernate.hbm2ddl.auto` | `create-drop` (+ `import.sql` seed) | `validate` (never `update`) |
| Schema | created by Hibernate on deploy | `docs/db/schema-postgres.sql`, run once |
| Credentials | none (ExampleDS) | env vars `DB_USER`, `DB_PASSWORD` read by WildFly |

How it works: `pom.xml` has a `prod` Maven profile. At build time, Maven replaces `${db.datasource}`, `${db.schema}` and `${db.showSql}` in `META-INF/persistence.xml` (resource filtering). Same code, two configurations, no password in the repository.

---

## 1. Install PostgreSQL (once)

1. Download the Windows installer from https://www.postgresql.org/download/windows/ (EDB installer, version 16 or 17).
2. Install with defaults (port **5432**). Choose a password for the `postgres` superuser and remember it.
3. Open **SQL Shell (psql)** from the Start menu, press Enter for the defaults, type the `postgres` password.

## 2. Create the database and a user (once)

In psql (choose your own password instead of `change-me`):
```sql
CREATE USER peertutor WITH PASSWORD 'change-me';
CREATE DATABASE peertutor OWNER peertutor;
\q
```

## 3. Create the tables and seed subjects (once)

From the repository folder (Windows PowerShell; adjust the PostgreSQL version in the path):
```
& "C:\Program Files\PostgreSQL\17\bin\psql.exe" -U peertutor -d peertutor -f docs\db\schema-postgres.sql
```
Expected: `CREATE TABLE` ×7, `ALTER TABLE` ×8, `INSERT 0 1` ×5.

## 4. Add the driver and datasource to WildFly (once)

1. Download the PostgreSQL JDBC driver jar (42.7.x) from https://jdbc.postgresql.org/download/ and save it, e.g. `C:\DevTools\postgresql-42.7.5.jar`.
2. Edit `docs/wildfly-postgres.cli`: put that exact path on the `module add` line.
3. Set the credentials as Windows environment variables (only on your machine, never in Git):
   ```
   setx DB_USER peertutor
   setx DB_PASSWORD change-me
   ```
   Close and reopen the terminal (and IntelliJ) so they are visible.
4. Start WildFly, then run:
   ```
   D:\DevWork\University\L3\Server\wildfly\bin\jboss-cli.bat --connect --file=docs\wildfly-postgres.cli
   ```
   Expected last line: `"outcome" => "success"` with `"result" => [true]` (the connection test).

## 5. Build and deploy for production, outside the IDE (R10)

1. Stop WildFly in IntelliJ.
2. Build the production WAR: Maven panel → Profiles → tick **prod** → Lifecycle **clean** + **package** (or `mvn clean package -Pprod`).
3. Copy `target\peer-tutoring.war` to `D:\DevWork\University\L3\Server\wildfly\standalone\deployments\`.
4. Start WildFly from a terminal, not from IntelliJ, with the admin settings:
   ```
   cd D:\DevWork\University\L3\Server\wildfly\bin
   set ADMIN_EMAIL=admin@test.com
   set ADMIN_PASSWORD=<choose one>
   standalone.bat
   ```
5. Check the log: `Deployed "peer-tutoring.war"` and **no** `SchemaManagementException` (that would mean the tables don't match the entities).
6. Open http://localhost:8080/peer-tutoring/login, register a user, stop and start WildFly again: **the user is still there** (unlike H2).

## 6. Back to development

Untick the **prod** profile, build again, delete the WAR from `standalone/deployments`, and run WildFly from IntelliJ as before.

## Backup and restore (PRODUCTION_CHECKLIST)

```
pg_dump -h localhost -U peertutor -d peertutor -F c -f peertutor.backup
pg_restore -h localhost -U peertutor -d peertutor --clean --if-exists --no-owner peertutor.backup
```

## If something goes wrong

| Log message | Meaning | Fix |
|---|---|---|
| `WFLYCTL0412: Required services that are not installed: jboss.naming.context.java.jboss.datasources.PeerTutoringDS` | WAR built with `-Pprod` but no datasource | Step 4, or build without `-Pprod` |
| `SchemaManagementException: missing table` | Schema script not run | Step 3 |
| `password authentication failed for user "peertutor"` | Env vars missing or wrong | Step 4.3, then restart WildFly from a new terminal |
