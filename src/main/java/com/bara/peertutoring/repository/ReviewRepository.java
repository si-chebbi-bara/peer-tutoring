package com.bara.peertutoring.repository;

import com.bara.peertutoring.entity.Review;
import com.bara.peertutoring.service.ValidationException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import java.util.List;

@Stateless
public class ReviewRepository {

    @PersistenceContext(unitName = "peerTutoringPU")
    private EntityManager em;

    public void save(Review review) {
        try {
            em.persist(review);
            em.flush();
        } catch (PersistenceException e) {
            throw new ValidationException("You already reviewed this session.");
        }
    }

    public boolean existsForSession(Long sessionId) {
        return em.createQuery(
                        "SELECT COUNT(r) FROM Review r WHERE r.session.id = :sessionId", Long.class)
                .setParameter("sessionId", sessionId)
                .getSingleResult() > 0;
    }

    public List<Long> findReviewedSessionIds(Long studentId) {
        return em.createQuery(
                        "SELECT r.session.id FROM Review r WHERE r.session.student.id = :studentId", Long.class)
                .setParameter("studentId", studentId)
                .getResultList();
    }
}