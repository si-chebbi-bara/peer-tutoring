package com.bara.peertutoring;

import com.bara.peertutoring.entity.Availability;
import com.bara.peertutoring.entity.Role;
import com.bara.peertutoring.entity.Subject;
import com.bara.peertutoring.entity.TutorProfile;
import com.bara.peertutoring.entity.TutoringSession;
import com.bara.peertutoring.entity.User;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Small helpers to build entities for unit tests (no database).
 * Entities have no setId(), because the database creates ids, so tests set them by reflection.
 */
public final class TestData {

    private TestData() {
    }

    public static <T> T withId(T entity, Long id) {
        setField(entity, "id", id);
        return entity;
    }

    public static void setField(Object target, String name, Object value) {
        try {
            Field f = findField(target.getClass(), name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // look in the parent class
            }
        }
        throw new NoSuchFieldException(name);
    }

    public static User user(Long id, String email, Role role) {
        return withId(new User(email, "hash", "Test " + id, role), id);
    }

    /** An approved tutor who teaches the subject and is free every Monday 09:00-17:00. */
    public static TutorProfile approvedTutor(Long profileId, User tutorUser, Subject subject) {
        TutorProfile tutor = withId(new TutorProfile(tutorUser, "bio", new BigDecimal("20.00")), profileId);
        tutor.setApproved(true);
        tutor.getSubjects().add(subject);
        tutor.getAvailabilities().add(
                new Availability(tutor, DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(17, 0)));
        return tutor;
    }

    /** The next Monday that is at least one day after today. */
    public static LocalDate nextMonday() {
        LocalDate d = LocalDate.now().plusDays(1);
        while (d.getDayOfWeek() != DayOfWeek.MONDAY) {
            d = d.plusDays(1);
        }
        return d;
    }

    public static TutoringSession session(Long id, User student, TutorProfile tutor, Subject subject) {
        return withId(new TutoringSession(student, tutor, subject, nextMonday(),
                LocalTime.of(10, 0), LocalTime.of(11, 0)), id);
    }
}
