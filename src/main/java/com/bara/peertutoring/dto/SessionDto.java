package com.bara.peertutoring.dto;

import com.bara.peertutoring.entity.TutoringSession;
import java.time.LocalDate;
import java.time.LocalTime;

public record SessionDto(Long id, LocalDate date, LocalTime start, LocalTime end,
                         String tutorName, String studentName, String subject, String status) {

    public static SessionDto from(TutoringSession s) {
        return new SessionDto(s.getId(), s.getSessionDate(), s.getStartTime(), s.getEndTime(),
                s.getTutor().getUser().getFullName(), s.getStudent().getFullName(),
                s.getSubject().getName(), s.getStatus().name());
    }
}
