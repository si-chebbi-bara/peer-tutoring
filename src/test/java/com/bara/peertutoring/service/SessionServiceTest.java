package com.bara.peertutoring.service;

import static com.bara.peertutoring.TestData.approvedTutor;
import static com.bara.peertutoring.TestData.nextMonday;
import static com.bara.peertutoring.TestData.session;
import static com.bara.peertutoring.TestData.user;
import static com.bara.peertutoring.TestData.withId;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bara.peertutoring.entity.Role;
import com.bara.peertutoring.entity.SessionStatus;
import com.bara.peertutoring.entity.Subject;
import com.bara.peertutoring.entity.TutorProfile;
import com.bara.peertutoring.entity.TutoringSession;
import com.bara.peertutoring.entity.User;
import com.bara.peertutoring.repository.AvailabilityRepository;
import com.bara.peertutoring.repository.SessionRepository;
import com.bara.peertutoring.repository.SubjectRepository;
import com.bara.peertutoring.repository.TutorProfileRepository;
import com.bara.peertutoring.repository.UserRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for SessionService: booking rules, the status flow, and the ownership check (IDOR).
 * The repositories are Mockito mocks, so no server and no database are needed.
 */
@ExtendWith(MockitoExtension.class)
class SessionServiceTest {

    @Mock SessionRepository sessionRepository;
    @Mock TutorProfileRepository tutorProfileRepository;
    @Mock SubjectRepository subjectRepository;
    @Mock UserRepository userRepository;
    @Mock AvailabilityRepository availabilityRepository;

    @InjectMocks SessionService service;

    User studentA;
    User studentB;
    User tutorUser;
    Subject math;
    TutorProfile tutor;
    TutoringSession sessionOfA;

    @BeforeEach
    void setUp() {
        studentA = user(1L, "a@test.com", Role.STUDENT);
        studentB = user(2L, "b@test.com", Role.STUDENT);
        tutorUser = user(3L, "t@test.com", Role.TUTOR);
        math = withId(new Subject("Mathematics"), 10L);
        tutor = approvedTutor(20L, tutorUser, math);
        sessionOfA = session(100L, studentA, tutor, math);
    }

    // ---------- ownership (IDOR) ----------

    @Test
    void studentOfTheSessionIsAParticipant() {
        when(sessionRepository.findById(100L)).thenReturn(sessionOfA);
        assertSame(sessionOfA, service.assertParticipant(100L, studentA.getId()));
    }

    @Test
    void tutorOfTheSessionIsAParticipant() {
        when(sessionRepository.findById(100L)).thenReturn(sessionOfA);
        assertSame(sessionOfA, service.assertParticipant(100L, tutorUser.getId()));
    }

    @Test
    void otherStudentGetsNotFoundNotForbidden() {
        when(sessionRepository.findById(100L)).thenReturn(sessionOfA);
        NotFoundException e = assertThrows(NotFoundException.class,
                () -> service.assertParticipant(100L, studentB.getId()));
        // Same message as a session that doesn't exist, so B can't even learn that it exists
        assertEquals("Session not found.", e.getMessage());
    }

    @Test
    void unknownSessionGetsTheSameNotFound() {
        when(sessionRepository.findById(999L)).thenReturn(null);
        NotFoundException e = assertThrows(NotFoundException.class,
                () -> service.assertParticipant(999L, studentA.getId()));
        assertEquals("Session not found.", e.getMessage());
    }

    @Test
    void strangerCannotChangeStatusAndNothingIsSaved() {
        when(sessionRepository.findById(100L)).thenReturn(sessionOfA);
        assertThrows(NotFoundException.class, () -> service.changeStatus(studentB.getId(), 100L, "cancel"));
        assertEquals(SessionStatus.REQUESTED, sessionOfA.getStatus());
        verify(sessionRepository, never()).flush();
    }

    // ---------- status flow ----------

    @Test
    void tutorAcceptsARequestedSession() {
        when(sessionRepository.findById(100L)).thenReturn(sessionOfA);
        service.changeStatus(tutorUser.getId(), 100L, "accept");
        assertEquals(SessionStatus.ACCEPTED, sessionOfA.getStatus());
        verify(sessionRepository).flush();
    }

    @Test
    void studentCannotAcceptHisOwnRequest() {
        when(sessionRepository.findById(100L)).thenReturn(sessionOfA);
        assertThrows(ValidationException.class, () -> service.changeStatus(studentA.getId(), 100L, "accept"));
        assertEquals(SessionStatus.REQUESTED, sessionOfA.getStatus());
    }

    @Test
    void studentCanCancelARequestedSession() {
        when(sessionRepository.findById(100L)).thenReturn(sessionOfA);
        service.changeStatus(studentA.getId(), 100L, "cancel");
        assertEquals(SessionStatus.CANCELLED, sessionOfA.getStatus());
    }

    @Test
    void completedSessionCannotBeCancelled() {
        sessionOfA.setStatus(SessionStatus.COMPLETED);
        when(sessionRepository.findById(100L)).thenReturn(sessionOfA);
        assertThrows(ValidationException.class, () -> service.changeStatus(studentA.getId(), 100L, "cancel"));
        assertEquals(SessionStatus.COMPLETED, sessionOfA.getStatus());
    }

    @Test
    void requestedSessionCannotBeCompletedDirectly() {
        when(sessionRepository.findById(100L)).thenReturn(sessionOfA);
        assertThrows(ValidationException.class, () -> service.changeStatus(tutorUser.getId(), 100L, "complete"));
    }

    // ---------- booking rules ----------

    private void bookingMocks() {
        when(userRepository.findById(1L)).thenReturn(studentA);
        when(tutorProfileRepository.findById(20L)).thenReturn(tutor);
        when(subjectRepository.findById(10L)).thenReturn(math);
    }

    @Test
    void validRequestIsSaved() {
        bookingMocks();
        when(sessionRepository.countOverlapping(anyLong(), any(), any(), any())).thenReturn(0L);
        TutoringSession s = service.request(1L, 20L, "10", nextMonday().toString(), "10:00", "11:00");
        assertEquals(SessionStatus.REQUESTED, s.getStatus());
        verify(sessionRepository).save(s);
    }

    @Test
    void tutorIsLockedBeforeTheOverlapCheck() {
        bookingMocks();
        service.request(1L, 20L, "10", nextMonday().toString(), "10:00", "11:00");
        InOrder order = inOrder(tutorProfileRepository, sessionRepository);
        order.verify(tutorProfileRepository).lockForBooking(tutor);
        order.verify(sessionRepository).countOverlapping(anyLong(), any(), any(), any());
        order.verify(sessionRepository).save(any());
    }

    @Test
    void clashWithAnotherBookingIsAConflict() {
        bookingMocks();
        when(sessionRepository.countOverlapping(anyLong(), any(), any(), any())).thenReturn(1L);
        assertThrows(ConflictException.class,
                () -> service.request(1L, 20L, "10", nextMonday().toString(), "10:00", "11:00"));
        verify(sessionRepository, never()).save(any());
    }

    @Test
    void pastDateIsRejected() {
        bookingMocks();
        String yesterday = LocalDate.now().minusDays(1).toString();
        assertThrows(ValidationException.class,
                () -> service.request(1L, 20L, "10", yesterday, "10:00", "11:00"));
    }

    @Test
    void endBeforeStartIsRejected() {
        bookingMocks();
        assertThrows(ValidationException.class,
                () -> service.request(1L, 20L, "10", nextMonday().toString(), "11:00", "10:00"));
    }

    @Test
    void timeOutsideTheTutorsSlotIsRejected() {
        bookingMocks();
        assertThrows(ValidationException.class,
                () -> service.request(1L, 20L, "10", nextMonday().toString(), "17:00", "18:00"));
    }

    @Test
    void tutorCannotBookASession() {
        when(userRepository.findById(3L)).thenReturn(tutorUser);
        assertThrows(ForbiddenException.class,
                () -> service.request(3L, 20L, "10", nextMonday().toString(), "10:00", "11:00"));
    }

    @Test
    void unapprovedTutorIsNotFound() {
        tutor.setApproved(false);
        when(userRepository.findById(1L)).thenReturn(studentA);
        when(tutorProfileRepository.findById(20L)).thenReturn(tutor);
        assertThrows(NotFoundException.class,
                () -> service.request(1L, 20L, "10", nextMonday().toString(), "10:00", "11:00"));
    }
}
