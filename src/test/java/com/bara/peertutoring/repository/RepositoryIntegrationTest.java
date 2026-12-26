package com.bara.peertutoring.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bara.peertutoring.TestData;
import com.bara.peertutoring.entity.Availability;
import com.bara.peertutoring.entity.Review;
import com.bara.peertutoring.entity.Role;
import com.bara.peertutoring.entity.SessionStatus;
import com.bara.peertutoring.entity.Subject;
import com.bara.peertutoring.entity.TutorProfile;
import com.bara.peertutoring.entity.TutoringSession;
import com.bara.peertutoring.entity.User;
import com.bara.peertutoring.service.ConflictException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.Persistence;
import jakarta.persistence.RollbackException;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Integration test: the real repositories, real JPQL and real Hibernate on an in-memory H2 database.
 * In WildFly the container injects the EntityManager (@PersistenceContext) and runs the JTA transaction;
 * here the test does both by hand.
 */
class RepositoryIntegrationTest {

    static EntityManagerFactory emf;
    static final AtomicInteger COUNTER = new AtomicInteger();

    EntityManager em;
    UserRepository users;
    SessionRepository sessions;
    ReviewRepository reviews;
    TutorProfileRepository tutors;

    // test data, new for every test
    Subject math;
    User studentA;
    User studentB;
    User tutorUser;
    TutorProfile tutor;
    LocalDate monday;

    @BeforeAll
    static void startDatabase() {
        emf = Persistence.createEntityManagerFactory("testPU");
    }

    @AfterAll
    static void stopDatabase() {
        emf.close();
    }

    @BeforeEach
    void setUp() {
        em = emf.createEntityManager();
        users = inject(new UserRepository());
        sessions = inject(new SessionRepository());
        reviews = inject(new ReviewRepository());
        tutors = inject(new TutorProfileRepository());

        int n = COUNTER.incrementAndGet();   // unique emails/names: all tests share one database
        monday = TestData.nextMonday();
        em.getTransaction().begin();
        math = new Subject("Math " + n);
        em.persist(math);
        studentA = newUser("a" + n + "@test.com", Role.STUDENT);
        studentB = newUser("b" + n + "@test.com", Role.STUDENT);
        tutorUser = newUser("t" + n + "@test.com", Role.TUTOR);
        tutor = new TutorProfile(tutorUser, "bio", new BigDecimal("20.00"));
        tutor.setApproved(true);
        tutor.getSubjects().add(math);
        em.persist(tutor);
        em.persist(new Availability(tutor, DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(17, 0)));
        em.getTransaction().commit();
    }

    @AfterEach
    void tearDown() {
        if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
        }
        em.close();
    }

    private <T> T inject(T repository) {
        TestData.setField(repository, "em", em);   // what @PersistenceContext does in the server
        return repository;
    }

    private User newUser(String email, Role role) {
        User u = new User(email, "hash", email, role);
        em.persist(u);
        return u;
    }

    private TutoringSession book(User student, int startHour, int endHour, SessionStatus status) {
        em.getTransaction().begin();
        TutoringSession s = new TutoringSession(student, tutor, math, monday,
                LocalTime.of(startHour, 0), LocalTime.of(endHour, 0));
        s.setStatus(status);
        sessions.save(s);
        em.getTransaction().commit();
        return s;
    }

    @Test
    void findByEmailFindsOnlyThatUser() {
        assertEquals(studentA.getId(), users.findByEmail(studentA.getEmail()).getId());
        assertNull(users.findByEmail("nobody@test.com"));
    }

    @Test
    void overlapQueryCountsOnlyActiveBookingsThatReallyOverlap() {
        book(studentA, 10, 11, SessionStatus.REQUESTED);
        book(studentA, 14, 15, SessionStatus.CANCELLED);   // cancelled: frees the slot

        assertEquals(1, sessions.countOverlapping(tutor.getId(), monday, LocalTime.of(10, 30), LocalTime.of(11, 30)));
        assertEquals(0, sessions.countOverlapping(tutor.getId(), monday, LocalTime.of(11, 0), LocalTime.of(12, 0)));
        assertEquals(0, sessions.countOverlapping(tutor.getId(), monday, LocalTime.of(14, 0), LocalTime.of(15, 0)));
        assertEquals(0, sessions.countOverlapping(tutor.getId(), monday.plusWeeks(1),
                LocalTime.of(10, 0), LocalTime.of(11, 0)));
    }

    @Test
    void studentSeesOnlyHisOwnSessions() {
        book(studentA, 9, 10, SessionStatus.REQUESTED);
        book(studentB, 11, 12, SessionStatus.REQUESTED);

        List<TutoringSession> ofA = sessions.findForStudent(studentA.getId());
        assertEquals(1, ofA.size());
        assertEquals(studentA.getId(), ofA.get(0).getStudent().getId());
        assertEquals(2, sessions.findForTutorUser(tutorUser.getId()).size());
    }

    @Test
    void secondReviewForTheSameSessionIsRejectedByTheDatabase() {
        TutoringSession s = book(studentA, 9, 10, SessionStatus.COMPLETED);

        em.getTransaction().begin();
        reviews.save(new Review(s, 4, "good"));
        em.getTransaction().commit();
        assertTrue(reviews.existsForSession(s.getId()));

        em.getTransaction().begin();
        assertThrows(ConflictException.class, () -> reviews.save(new Review(s, 5, "again")));   // unique session_id
        em.getTransaction().rollback();
    }

    @Test
    void ratingAverageForTheTutor() {
        TutoringSession s1 = book(studentA, 9, 10, SessionStatus.COMPLETED);
        TutoringSession s2 = book(studentB, 10, 11, SessionStatus.COMPLETED);
        em.getTransaction().begin();
        reviews.save(new Review(s1, 5, ""));
        reviews.save(new Review(s2, 2, ""));
        em.getTransaction().commit();

        assertEquals(2, reviews.countForTutorUser(tutorUser.getId()));
        assertEquals(3.5, reviews.averageForTutorUser(tutorUser.getId()), 0.001);
    }

    @Test
    void searchShowsOnlyApprovedTutorsFreeThatDay() {
        assertEquals(1, tutors.searchApproved(math.getId(), null).size());
        assertEquals(1, tutors.searchApproved(math.getId(), DayOfWeek.MONDAY).size());
        assertEquals(0, tutors.searchApproved(math.getId(), DayOfWeek.TUESDAY).size());

        em.getTransaction().begin();
        tutor.setApproved(false);
        em.getTransaction().commit();
        assertEquals(0, tutors.searchApproved(math.getId(), null).size());
    }

    @Test
    void versionStopsTwoPeopleChangingTheSameSessionAtOnce() {
        Long id = book(studentA, 9, 10, SessionStatus.REQUESTED).getId();

        // Two users load the same session at the same time (version = 0 for both)
        EntityManager tutorWindow = emf.createEntityManager();
        EntityManager studentWindow = emf.createEntityManager();
        try {
            TutoringSession seenByTutor = tutorWindow.find(TutoringSession.class, id);
            TutoringSession seenByStudent = studentWindow.find(TutoringSession.class, id);

            tutorWindow.getTransaction().begin();
            seenByTutor.setStatus(SessionStatus.ACCEPTED);
            tutorWindow.getTransaction().commit();           // first one wins, version becomes 1

            studentWindow.getTransaction().begin();
            seenByStudent.setStatus(SessionStatus.CANCELLED);
            RollbackException e = assertThrows(RollbackException.class,
                    () -> studentWindow.getTransaction().commit());   // still has version 0 -> rejected
            assertTrue(e.getCause() instanceof OptimisticLockException);
        } finally {
            tutorWindow.close();
            studentWindow.close();
        }

        em.clear();
        TutoringSession saved = em.find(TutoringSession.class, id);
        assertNotNull(saved);
        assertEquals(SessionStatus.ACCEPTED, saved.getStatus());
    }

    @Test
    void secondBookingWaitsForTheFirstAndThenSeesIt() throws Exception {
        LocalTime ten = LocalTime.of(10, 0);
        LocalTime eleven = LocalTime.of(11, 0);

        // First booking: lock, check, save, but no commit yet
        em.getTransaction().begin();
        tutors.lockForBooking(tutor);
        assertEquals(0, sessions.countOverlapping(tutor.getId(), monday, ten, eleven));
        sessions.save(new TutoringSession(studentA, tutor, math, monday, ten, eleven));
        em.flush();

        // Second booking at the same moment, in its own transaction
        CompletableFuture<Long> second = CompletableFuture.supplyAsync(() -> {
            EntityManager em2 = emf.createEntityManager();
            try {
                TutorProfileRepository tutors2 = new TutorProfileRepository();
                SessionRepository sessions2 = new SessionRepository();
                TestData.setField(tutors2, "em", em2);
                TestData.setField(sessions2, "em", em2);
                em2.getTransaction().begin();
                tutors2.lockForBooking(tutors2.findById(tutor.getId()));   // waits for the first commit
                long clashes = sessions2.countOverlapping(tutor.getId(), monday, ten, eleven);
                em2.getTransaction().rollback();
                return clashes;
            } finally {
                em2.close();
            }
        });
        assertThrows(TimeoutException.class, () -> second.get(500, TimeUnit.MILLISECONDS));

        em.getTransaction().commit();
        assertEquals(1, second.get(5, TimeUnit.SECONDS));   // the clash is visible: SessionService answers 409
    }
}
