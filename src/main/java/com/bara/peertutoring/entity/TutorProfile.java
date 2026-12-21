package com.bara.peertutoring.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "tutor_profile")
public class TutorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(length = 1000)
    private String bio;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal hourlyRate;

    @Column(nullable = false)
    private boolean approved = false;

    @ManyToMany
    @JoinTable(name = "tutor_subject",
            joinColumns = @JoinColumn(name = "tutor_profile_id"),
            inverseJoinColumns = @JoinColumn(name = "subject_id"))
    private Set<Subject> subjects = new HashSet<>();

    @OneToMany(mappedBy = "tutorProfile")
    private List<Availability> availabilities = new ArrayList<>();

    @OneToMany(mappedBy = "tutor")
    private List<TutoringSession> sessions = new ArrayList<>();

    protected TutorProfile() { }

    public TutorProfile(User user, String bio, BigDecimal hourlyRate) {
        this.user = user;
        this.bio = bio;
        this.hourlyRate = hourlyRate;
    }

    public Long getId() { return id; }

    public User getUser() { return user; }

    public String getBio() { return bio; }

    public void setBio(String bio) { this.bio = bio; }

    public BigDecimal getHourlyRate() { return hourlyRate; }

    public void setHourlyRate(BigDecimal hourlyRate) { this.hourlyRate = hourlyRate; }

    public boolean isApproved() { return approved; }

    public void setApproved(boolean approved) { this.approved = approved; }

    public Set<Subject> getSubjects() { return subjects; }

    public List<Availability> getAvailabilities() { return availabilities; }

    public List<TutoringSession> getSessions() { return sessions; }
}