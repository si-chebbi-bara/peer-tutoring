package com.bara.peertutoring.dto;

import com.bara.peertutoring.entity.Subject;
import com.bara.peertutoring.entity.TutorProfile;
import java.math.BigDecimal;
import java.util.List;

public record TutorDto(Long id, String name, String bio, BigDecimal hourlyRate, List<String> subjects) {

    public static TutorDto from(TutorProfile t) {
        return new TutorDto(t.getId(), t.getUser().getFullName(), t.getBio(), t.getHourlyRate(),
                t.getSubjects().stream().map(Subject::getName).sorted().toList());
    }
}
