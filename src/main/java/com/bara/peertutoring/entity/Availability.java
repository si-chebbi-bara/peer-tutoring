package com.bara.peertutoring.entity;

import jakarta.persistence.*;
import java.time.DayOfWeek;
import java.time.LocalTime;

@Entity
@Table(name = "availability")
public class Availability {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tutor_profile_id", nullable = false)
    private TutorProfile tutorProfile;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private DayOfWeek dayOfWeek;

    @Column(nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private LocalTime endTime;


    protected Availability() { }

    public Availability(TutorProfile tutorProfile, DayOfWeek dayOfWeek,
                        LocalTime startTime, LocalTime endTime) {
        this.tutorProfile = tutorProfile;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public Long getId() { return id; }

    public TutorProfile getTutorProfile() { return tutorProfile; }

    public DayOfWeek getDayOfWeek() { return dayOfWeek; }

    public LocalTime getStartTime() { return startTime; }

    public LocalTime getEndTime() { return endTime; }
}