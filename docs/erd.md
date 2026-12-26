# Entity-relationship diagram

Six entities, seven tables (`tutor_subject` is the join table of the many-to-many). The reasons behind the design are in [`design.md`](design.md), section 3.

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

If the diagram is not drawn, open this file on GitHub or in IntelliJ with the Mermaid plugin. The same information as a table:

| Relationship | JPA mapping | Foreign key | Meaning |
|---|---|---|---|
| User 1 to 0..1 TutorProfile | `TutorProfile.user` `@OneToOne` | `tutor_profile.user_id`, unique | only tutors have a profile |
| TutorProfile 1 to many Availability | `Availability.tutorProfile` `@ManyToOne` (owner), `TutorProfile.availabilities` `@OneToMany(mappedBy)` | `availability.tutor_profile_id` | weekly slots |
| TutorProfile many to many Subject | `TutorProfile.subjects` `@ManyToMany` | `tutor_subject` (both ids are the key) | what the tutor teaches |
| User 1 to many TutoringSession | `TutoringSession.student` `@ManyToOne` | `tutoring_session.student_id` | who booked |
| TutorProfile 1 to many TutoringSession | `TutoringSession.tutor` `@ManyToOne` (owner), `TutorProfile.sessions` `@OneToMany(mappedBy)` | `tutoring_session.tutor_profile_id` | who teaches |
| Subject 1 to many TutoringSession | `TutoringSession.subject` `@ManyToOne` | `tutoring_session.subject_id` | about what |
| TutoringSession 1 to 0..1 Review | `Review.session` `@OneToOne` | `review.session_id`, unique | one review per session |

The side with the foreign key owns the relationship. `mappedBy` marks the inverse side.

## Bound parameters in the SQL log

This is the development log for one booking (`hibernate.show_sql=true`). Every value is a `?`, so no user text becomes SQL:

```sql
select tp1_0.id from tutor_profile tp1_0 where tp1_0.id=? for update
select count(ts1_0.id) from tutoring_session ts1_0 where ts1_0.tutor_profile_id=? and ts1_0.sessionDate=? and ts1_0.status in (?,?) and ts1_0.startTime<? and ?<ts1_0.endTime
insert into tutoring_session (endTime,sessionDate,startTime,status,student_id,subject_id,tutor_profile_id,version,id) values (?,?,?,?,?,?,?,?,default)
```

The production tables are created by [`db/schema-postgres.sql`](db/schema-postgres.sql).
