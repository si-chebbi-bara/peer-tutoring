package com.bara.peertutoring.service;

import com.bara.peertutoring.dto.AvailabilityDto;
import com.bara.peertutoring.entity.Availability;
import com.bara.peertutoring.entity.TutorProfile;
import com.bara.peertutoring.repository.AvailabilityRepository;
import com.bara.peertutoring.repository.TutorProfileRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Stateless
public class AvailabilityService {

    @Inject
    private AvailabilityRepository availabilityRepository;

    @Inject
    private TutorProfileRepository tutorProfileRepository;

    public List<Availability> listForUser(Long userId) {
        TutorProfile profile = tutorProfileRepository.findByUserId(userId);
        if (profile == null) {
            return new ArrayList<>();
        }
        List<Availability> slots = new ArrayList<>(availabilityRepository.findByTutorProfileId(profile.getId()));
        slots.sort(Comparator.comparing(Availability::getDayOfWeek)
                .thenComparing(Availability::getStartTime));
        return slots;
    }

    public List<AvailabilityDto> listForApi(Long userId) {
        return listForUser(userId).stream().map(AvailabilityDto::from).toList();
    }

    public void addSlot(Long userId, String dayText, String startText, String endText) {
        TutorProfile profile = tutorProfileRepository.findByUserId(userId);
        if (profile == null) {
            throw new ValidationException("Save your tutor profile first.");
        }
        DayOfWeek day;
        LocalTime start;
        LocalTime end;
        try {
            day = DayOfWeek.valueOf(dayText);
            start = LocalTime.parse(startText);
            end = LocalTime.parse(endText);
        } catch (IllegalArgumentException | NullPointerException | DateTimeParseException e) {
            throw new ValidationException("Choose a valid day and times.");
        }
        if (!start.isBefore(end)) {
            throw new ValidationException("Start time must be before end time.");
        }
        for (Availability slot : availabilityRepository.findByTutorProfileId(profile.getId())) {
            if (slot.getDayOfWeek() == day
                    && start.isBefore(slot.getEndTime())
                    && slot.getStartTime().isBefore(end)) {
                throw new ValidationException("This slot overlaps another slot on " + day + ".");
            }
        }
        availabilityRepository.save(new Availability(profile, day, start, end));
    }

    public void deleteSlot(Long userId, Long slotId) {
        Availability slot = (slotId == null) ? null : availabilityRepository.findById(slotId);
        if (slot == null || !slot.getTutorProfile().getUser().getId().equals(userId)) {
            throw new NotFoundException("Slot not found.");
        }
        availabilityRepository.delete(slot);
    }
}
