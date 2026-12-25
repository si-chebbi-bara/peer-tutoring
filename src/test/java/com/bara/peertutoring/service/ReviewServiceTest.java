package com.bara.peertutoring.service;

import static com.bara.peertutoring.TestData.approvedTutor;
import static com.bara.peertutoring.TestData.session;
import static com.bara.peertutoring.TestData.user;
import static com.bara.peertutoring.TestData.withId;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bara.peertutoring.entity.Review;
import com.bara.peertutoring.entity.Role;
import com.bara.peertutoring.entity.SessionStatus;
import com.bara.peertutoring.entity.Subject;
import com.bara.peertutoring.entity.TutoringSession;
import com.bara.peertutoring.entity.User;
import com.bara.peertutoring.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Unit tests for ReviewService: only the student, only COMPLETED sessions, one review, rating 1-5. */
@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock ReviewRepository reviewRepository;
    @Mock SessionService sessionService;
    @InjectMocks ReviewService service;

    User student;
    User tutorUser;
    TutoringSession completed;

    @BeforeEach
    void setUp() {
        student = user(1L, "a@test.com", Role.STUDENT);
        tutorUser = user(3L, "t@test.com", Role.TUTOR);
        Subject math = withId(new Subject("Mathematics"), 10L);
        completed = session(100L, student, approvedTutor(20L, tutorUser, math), math);
        completed.setStatus(SessionStatus.COMPLETED);
    }

    @Test
    void studentReviewsACompletedSession() {
        when(sessionService.assertParticipant(100L, 1L)).thenReturn(completed);
        Review r = service.create(1L, 100L, "5", "  Great tutor  ");
        assertEquals(5, r.getRating());
        assertEquals("Great tutor", r.getComment());
        verify(reviewRepository).save(r);
    }

    @Test
    void ownershipIsCheckedFirst() {
        when(sessionService.assertParticipant(100L, 2L)).thenThrow(new NotFoundException("Session not found."));
        assertThrows(NotFoundException.class, () -> service.create(2L, 100L, "5", "hi"));
        verify(reviewRepository, never()).save(any());
    }

    @Test
    void tutorCannotReviewHisOwnSession() {
        when(sessionService.assertParticipant(100L, 3L)).thenReturn(completed);
        assertThrows(ForbiddenException.class, () -> service.create(3L, 100L, "5", "hi"));
    }

    @Test
    void sessionThatIsNotCompletedCannotBeReviewed() {
        completed.setStatus(SessionStatus.ACCEPTED);
        when(sessionService.assertParticipant(100L, 1L)).thenReturn(completed);
        assertThrows(ValidationException.class, () -> service.create(1L, 100L, "5", "hi"));
    }

    @Test
    void secondReviewIsAConflict() {
        when(sessionService.assertParticipant(100L, 1L)).thenReturn(completed);
        when(reviewRepository.existsForSession(100L)).thenReturn(true);
        assertThrows(ConflictException.class, () -> service.create(1L, 100L, "4", "again"));
    }

    @Test
    void ratingOutsideOneToFiveIsRejected() {
        when(sessionService.assertParticipant(100L, 1L)).thenReturn(completed);
        assertThrows(ValidationException.class, () -> service.create(1L, 100L, "9", "hi"));
        assertThrows(ValidationException.class, () -> service.create(1L, 100L, "abc", "hi"));
        verify(reviewRepository, never()).save(any());
    }
}
