package com.bara.peertutoring.service;

import com.bara.peertutoring.dto.SessionDto;
import com.bara.peertutoring.entity.Availability;
import com.bara.peertutoring.entity.Role;
import com.bara.peertutoring.entity.Subject;
import com.bara.peertutoring.entity.TutorProfile;
import com.bara.peertutoring.entity.TutoringSession;
import com.bara.peertutoring.entity.User;
import com.bara.peertutoring.repository.*;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import com.bara.peertutoring.entity.SessionStatus;

@Stateless
public class SessionService {

    @Inject
    private SessionRepository sessionRepository;

    @Inject
    private TutorProfileRepository tutorProfileRepository;

    @Inject
    private SubjectRepository subjectRepository;

    @Inject
    private UserRepository userRepository;

    @Inject
    private AvailabilityRepository availabilityRepository;

    public TutoringSession request(Long studentId, Long tutorProfileId, String subjectIdText,
                                   String dateText, String startText, String endText) {
        User student = userRepository.findById(studentId);
        if (student == null || student.getRole() != Role.STUDENT) {
            throw new ForbiddenException("Only students can request a session.");
        }

        // Lock the tutor row for this transaction: concurrent bookings of the same tutor wait here,
        // so "check for a clash, then save" can't be passed by two requests at once.
        TutorProfile tutor = (tutorProfileId == null) ? null : tutorProfileRepository.findByIdForBooking(tutorProfileId);
        if (tutor == null || !tutor.isApproved()) {
            throw new NotFoundException("Tutor not found.");
        }

        Subject subject;
        try {
            subject = subjectRepository.findById(Long.valueOf(subjectIdText));
        } catch (NumberFormatException e) {
            subject = null;
        }
        if (subject == null || !tutor.getSubjects().contains(subject)) {
            throw new ValidationException("This tutor doesn't teach that subject.");
        }

        LocalDate date;
        LocalTime start;
        LocalTime end;
        try {
            date = LocalDate.parse(dateText);
            start = LocalTime.parse(startText);
            end = LocalTime.parse(endText);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new ValidationException("Choose a valid date and times.");
        }
        if (!date.isAfter(LocalDate.now())) {
            throw new ValidationException("Choose a date from tomorrow on.");
        }
        if (!start.isBefore(end)) {
            throw new ValidationException("Start time must be before end time.");
        }

        boolean insideSlot = false;
        for (Availability a : tutor.getAvailabilities()) {
            if (a.getDayOfWeek() == date.getDayOfWeek()
                    && !start.isBefore(a.getStartTime())
                    && !end.isAfter(a.getEndTime())) {
                insideSlot = true;
                break;
            }
        }
        if (!insideSlot) {
            throw new ValidationException("The tutor isn't available on " + date.getDayOfWeek()
                    + " from " + start + " to " + end + ".");
        }

        if (sessionRepository.countOverlapping(tutor.getId(), date, start, end) > 0) {
            throw new ConflictException("The tutor is already booked at that time.");
        }

        TutoringSession session = new TutoringSession(student, tutor, subject, date, start, end);
        sessionRepository.save(session);
        return session;
    }

    public List<TutoringSession> listForStudent(Long studentId) {
        return sessionRepository.findForStudent(studentId);
    }

    public TutorProfile tutorForBooking(Long tutorProfileId) {
        TutorProfile tutor = (tutorProfileId == null)
                ? null : tutorProfileRepository.findApprovedWithSubjects(tutorProfileId);
        if (tutor == null) {
            throw new ValidationException("Tutor not found.");
        }
        return tutor;
    }

    public List<Availability> slotsOf(Long tutorProfileId) {
        return availabilityRepository.findByTutorProfileId(tutorProfileId);
    }

    public List<TutoringSession> listForTutor(Long tutorUserId) {
        return sessionRepository.findForTutorUser(tutorUserId);
    }

    public TutoringSession assertParticipant(Long sessionId, Long userId) {
        TutoringSession session = (sessionId == null) ? null : sessionRepository.findById(sessionId);
        if (session == null || userId == null) {
            throw new NotFoundException("Session not found.");
        }
        boolean isStudent = session.getStudent().getId().equals(userId);
        boolean isTutor = session.getTutor().getUser().getId().equals(userId);
        if (!isStudent && !isTutor) {
            throw new NotFoundException("Session not found.");
        }
        return session;
    }

    public void changeStatus(Long userId, Long sessionId, String action) {
        TutoringSession session = assertParticipant(sessionId, userId);
        boolean isTutor = session.getTutor().getUser().getId().equals(userId);

        SessionStatus current = session.getStatus();
        SessionStatus next;
        if ("accept".equals(action) && isTutor && current == SessionStatus.REQUESTED) {
            next = SessionStatus.ACCEPTED;
        } else if ("decline".equals(action) && isTutor && current == SessionStatus.REQUESTED) {
            next = SessionStatus.DECLINED;
        } else if ("complete".equals(action) && isTutor && current == SessionStatus.ACCEPTED) {
            next = SessionStatus.COMPLETED;
        } else if ("cancel".equals(action)
                && (current == SessionStatus.REQUESTED || current == SessionStatus.ACCEPTED)) {
            next = SessionStatus.CANCELLED;
        } else {
            throw new ValidationException("You can't " + action + " a session that is " + current + ".");
        }

        session.setStatus(next);
        sessionRepository.flush();
    }

    public SessionDto requestForApi(Long studentId, Long tutorProfileId, String subjectIdText,
                                    String dateText, String startText, String endText) {
        return SessionDto.from(request(studentId, tutorProfileId, subjectIdText, dateText, startText, endText));
    }

    public SessionDto changeStatusForApi(Long userId, Long sessionId, String action) {
        changeStatus(userId, sessionId, action);
        return SessionDto.from(sessionRepository.findById(sessionId));
    }
}
