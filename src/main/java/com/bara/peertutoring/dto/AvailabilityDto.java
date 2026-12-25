package com.bara.peertutoring.dto;

import com.bara.peertutoring.entity.Availability;
import java.time.LocalTime;

public record AvailabilityDto(Long id, String day, LocalTime start, LocalTime end) {

    public static AvailabilityDto from(Availability a) {
        return new AvailabilityDto(a.getId(), a.getDayOfWeek().name(), a.getStartTime(), a.getEndTime());
    }
}
