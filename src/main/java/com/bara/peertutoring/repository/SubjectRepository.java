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

    public Subject findById(Long id) {
        return em.find(Subject.class, id);
    }

    public void save(Subject subject) {
        em.persist(subject);
    }
}