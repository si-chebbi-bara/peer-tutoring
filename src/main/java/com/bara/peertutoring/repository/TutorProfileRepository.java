package com.bara.peertutoring.repository;

import com.bara.peertutoring.entity.TutorProfile;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.time.DayOfWeek;
import jakarta.persistence.TypedQuery;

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
    public List<TutorProfile> findPending() {
        return em.createQuery(
                        "SELECT DISTINCT t FROM TutorProfile t JOIN FETCH t.user LEFT JOIN FETCH t.subjects "
                                + "WHERE t.approved = false ORDER BY t.id",
                        TutorProfile.class)
                .getResultList();
    }

    public TutorProfile findById(Long id) {
        return em.find(TutorProfile.class, id);
    }

    /**
     * Locks the tutor's row (SELECT ... FOR UPDATE) until the transaction ends.
     * A second booking for the same tutor waits here until the first one commits.
     */
    public void lockForBooking(TutorProfile tutor) {
        em.lock(tutor, LockModeType.PESSIMISTIC_WRITE);
    }
    public List<TutorProfile> searchApproved(Long subjectId, DayOfWeek day) {
        String jpql = "SELECT DISTINCT t FROM TutorProfile t JOIN FETCH t.user JOIN t.subjects s "
                + "WHERE t.approved = true AND s.id = :subjectId";
        if (day != null) {
            jpql += " AND EXISTS (SELECT a FROM Availability a WHERE a.tutorProfile = t AND a.dayOfWeek = :day)";
        }
        jpql += " ORDER BY t.hourlyRate";

        TypedQuery<TutorProfile> query = em.createQuery(jpql, TutorProfile.class)
                .setParameter("subjectId", subjectId);
        if (day != null) {
            query.setParameter("day", day);
        }
        return query.getResultList();
    }
    public TutorProfile findApprovedWithSubjects(Long id) {
        return em.createQuery(
                        "SELECT t FROM TutorProfile t JOIN FETCH t.user LEFT JOIN FETCH t.subjects "
                                + "WHERE t.id = :id AND t.approved = true",
                        TutorProfile.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }
}