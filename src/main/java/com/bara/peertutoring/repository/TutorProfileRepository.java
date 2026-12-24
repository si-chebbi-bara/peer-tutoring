package com.bara.peertutoring.repository;

import com.bara.peertutoring.entity.TutorProfile;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class TutorProfileRepository {

    @PersistenceContext(unitName = "peerTutoringPU")
    private EntityManager em;

    public TutorProfile findByUserId(Long userId) {
        return em.createQuery(
                        "SELECT t FROM TutorProfile t LEFT JOIN FETCH t.subjects WHERE t.user.id = :userId",
                        TutorProfile.class)
                .setParameter("userId", userId)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public void save(TutorProfile profile) {
        em.persist(profile);
    }
}