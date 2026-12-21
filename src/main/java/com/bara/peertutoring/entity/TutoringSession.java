package com.bara.peertutoring.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "tutoring_session")
public class TutoringSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tutor_profile_id", nullable = false)
    private TutorProfile tutor;

    @ManyToOne(optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @Column(nullable = false)
    private LocalDate sessionDate;

    @Column(nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private LocalTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SessionStatus status = SessionStatus.REQUESTED;

    @Version
    private Long version;

    protected TutoringSession() { }

    public TutoringSession(User student, TutorProfile tutor, Subject subject,
                           LocalDate sessionDate, LocalTime startTime, LocalTime endTime) {
        this.student = student;
        this.tutor = tutor;
        this.subject = subject;
        this.sessionDate = sessionDate;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public Long getId() { return id; }

    public User getStudent() { return student; }

    public TutorProfile getTutor() { return tutor; }

    public Subject getSubject() { return subject; }

    public LocalDate getSessionDate() { return sessionDate; }

    public LocalTime getStartTime() { return startTime; }

    public LocalTime getEndTime() { return endTime; }

    public SessionStatus getStatus() { return status; }

    public void setStatus(SessionStatus status) { this.status = status; }
}