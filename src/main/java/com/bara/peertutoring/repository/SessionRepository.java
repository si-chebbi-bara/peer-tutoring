package com.bara.peertutoring.repository;

import com.bara.peertutoring.entity.SessionStatus;
import com.bara.peertutoring.entity.TutoringSession;
import com.bara.peertutoring.service.ValidationException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import jakarta.persistence.OptimisticLockException;


@Stateless
public class SessionRepository {

    @PersistenceContext(unitName = "peerTutoringPU")
    private EntityManager em;

    public void save(TutoringSession session) {
        em.persist(session);
    }

    public TutoringSession findById(Long id) {
        return em.find(TutoringSession.class, id);
    }

    public List<TutoringSession> findForStudent(Long studentId) {
        return em.createQuery(
                        "SELECT s FROM TutoringSession s JOIN FETCH s.tutor JOIN FETCH s.subject "
                                + "WHERE s.student.id = :studentId ORDER BY s.sessionDate, s.startTime",
                        TutoringSession.class)
                .setParameter("studentId", studentId)
                .getResultList();
    }

    public List<TutoringSession> findForTutorUser(Long tutorUserId) {
        return em.createQuery(
                        "SELECT s FROM TutoringSession s JOIN FETCH s.student JOIN FETCH s.subject "
                                + "WHERE s.tutor.user.id = :userId ORDER BY s.sessionDate, s.startTime",
                        TutoringSession.class)
                .setParameter("userId", tutorUserId)
                .getResultList();
    }

    public long countOverlapping(Long tutorProfileId, LocalDate date, LocalTime start, LocalTime end) {
        return em.createQuery(
                        "SELECT COUNT(s) FROM TutoringSession s WHERE s.tutor.id = :tutorId "
                                + "AND s.sessionDate = :date AND s.status IN :active "
                                + "AND s.startTime < :end AND :start < s.endTime",
                        Long.class)
                .setParameter("tutorId", tutorProfileId)
                .setParameter("date", date)
                .setParameter("active", List.of(SessionStatus.REQUESTED, SessionStatus.ACCEPTED))
                .setParameter("start", start)
                .setParameter("end", end)
                .getSingleResult();
    }
    public void flush() {
        try {
            em.flush();
        } catch (OptimisticLockException e) {
            throw new ValidationException("Someone else just changed this session. Reload and try again.");
        }
    }
}