package com.bara.peertutoring.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "review")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "session_id", nullable = false, unique = true)
    private TutoringSession session;

    @Column(nullable = false)
    private int rating;

    @Column(length = 1000)
    private String comment;

    protected Review() { }

    public Review(TutoringSession session, int rating, String comment) {
        this.session = session;
        this.rating = rating;
        this.comment = comment;
    }

    public Long getId() { return id; }

    public TutoringSession getSession() { return session; }

    public int getRating() { return rating; }

    public String getComment() { return comment; }
}=