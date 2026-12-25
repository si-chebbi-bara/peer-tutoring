package com.bara.peertutoring.repository;

import com.bara.peertutoring.entity.Subject;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class SubjectRepository {

    @PersistenceContext(unitName = "peerTutoringPU")
    private EntityManager em;

    public List<Subject> findAll() {
        return em.createQuery("SELECT s FROM Subject s ORDER BY s.name", Subject.class)
                .getResultList();
    }

    public List<Subject> findByNamePrefix(String prefix) {
        return em.createQuery(
                        "SELECT s FROM Subject s WHERE LOWER(s.name) LIKE :prefix ORDER BY s.name", Subject.class)
                .setParameter("prefix", prefix.toLowerCase() + "%")
                .getResultList();
    }

    public Subject findById(Long id) {
        return em.find(Subject.class, id);
    }

    public void save(Subject subject) {
        em.persist(subject);
    }
}