package com.bara.peertutoring.service;

import static com.bara.peertutoring.TestData.approvedTutor;
import static com.bara.peertutoring.TestData.user;
import static com.bara.peertutoring.TestData.withId;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bara.peertutoring.entity.Availability;
import com.bara.peertutoring.entity.Role;
import com.bara.peertutoring.entity.Subject;
import com.bara.peertutoring.entity.TutorProfile;
import com.bara.peertutoring.repository.AvailabilityRepository;
import com.bara.peertutoring.repository.TutorProfileRepository;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Unit tests for AvailabilityService: overlapping slots and who may delete a slot. */
@ExtendWith(MockitoExtension.class)
class AvailabilityServiceTest {

    @Mock AvailabilityRepository availabilityRepository;
    @Mock TutorProfileRepository tutorProfileRepository;
    @InjectMocks AvailabilityService service;

    TutorProfile tutorT;
    Availability mondaySlot;

    @BeforeEach
    void setUp() {
        Subject math = withId(new Subject("Mathematics"), 10L);
        tutorT = approvedTutor(20L, user(3L, "t@test.com", Role.TUTOR), math);
        mondaySlot = withId(new Availability(tutorT, DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(12, 0)), 50L);
    }

    @Test
    void ownerDeletesHisSlot() {
        when(availabilityRepository.findById(50L)).thenReturn(mondaySlot);
        service.deleteSlot(3L, 50L);
        verify(availabilityRepository).delete(mondaySlot);
    }

    @Test
    void otherTutorCannotDeleteTheSlot() {
        when(availabilityRepository.findById(50L)).thenReturn(mondaySlot);
        assertThrows(NotFoundException.class, () -> service.deleteSlot(4L, 50L));   // 404, not 403
        verify(availabilityRepository, never()).delete(any());
    }

    @Test
    void overlappingSlotIsRejected() {
        when(tutorProfileRepository.findByUserId(3L)).thenReturn(tutorT);
        when(availabilityRepository.findByTutorProfileId(20L)).thenReturn(List.of(mondaySlot));
        assertThrows(ValidationException.class, () -> service.addSlot(3L, "MONDAY", "11:00", "13:00"));
        verify(availabilityRepository, never()).save(any());
    }

    @Test
    void touchingSlotIsAllowed() {
        when(tutorProfileRepository.findByUserId(3L)).thenReturn(tutorT);
        when(availabilityRepository.findByTutorProfileId(20L)).thenReturn(List.of(mondaySlot));
        service.addSlot(3L, "MONDAY", "12:00", "14:00");   // starts exactly when the other ends
        verify(availabilityRepository).save(any(Availability.class));
    }

    @Test
    void badDayIsRejected() {
        when(tutorProfileRepository.findByUserId(3L)).thenReturn(tutorT);
        assertThrows(ValidationException.class, () -> service.addSlot(3L, "FUNDAY", "09:00", "10:00"));
    }
}
