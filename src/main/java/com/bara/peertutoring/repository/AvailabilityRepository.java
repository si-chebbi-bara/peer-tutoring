package com.bara.peertutoring.repository;

import com.bara.peertutoring.entity.Availability;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class AvailabilityRepository {

    @PersistenceContext(unitName = "peerTutoringPU")
    private EntityManager em;

    public List<Availability> findByTutorProfileId(Long tutorProfileId) {
        return em.createQuery(
                        "SELECT a FROM Availability a WHERE a.tutorProfile.id = :tpId", Availability.class)
                .setParameter("tpId", tutorProfileId)
                .getResultList();
    }

    public Availability findById(Long id) {
        return em.find(Availability.class, id);
    }

    public void save(Availability availability) {
        em.persist(availability);
    }

    public void delete(Availability availability) {
        em.remove(availability);
    }
}