package com.bara.peertutoring.service;

import com.bara.peertutoring.dto.TutorDto;
import com.bara.peertutoring.entity.Role;
import com.bara.peertutoring.entity.Subject;
import com.bara.peertutoring.entity.TutorProfile;
import com.bara.peertutoring.entity.User;
import com.bara.peertutoring.repository.SubjectRepository;
import com.bara.peertutoring.repository.TutorProfileRepository;
import com.bara.peertutoring.repository.UserRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import java.time.DayOfWeek;

@Stateless
public class TutorProfileService {

    private static final BigDecimal MAX_RATE = new BigDecimal("1000");

    @Inject
    private TutorProfileRepository tutorProfileRepository;

    @Inject
    private UserRepository userRepository;

    @Inject
    private SubjectRepository subjectRepository;

    public TutorProfile getForUser(Long userId) {
        return tutorProfileRepository.findByUserId(userId);
    }

    public TutorProfile saveProfile(Long userId, String bio, String hourlyRateText, String[] subjectIds) {
        String cleanBio = (bio == null) ? null : bio.trim();
        if (cleanBio != null && cleanBio.length() > 1000) {
            throw new ValidationException("Bio can have at most 1000 characters.");
        }
        BigDecimal rate = parseRate(hourlyRateText);
        Set<Subject> subjects = loadSubjects(subjectIds);

        TutorProfile profile = tutorProfileRepository.findByUserId(userId);
        if (profile == null) {
            User user = userRepository.findById(userId);
            if (user == null || user.getRole() != Role.TUTOR) {
                throw new ValidationException("Only tutors can have a tutor profile.");
            }
            profile = new TutorProfile(user, cleanBio, rate);
            tutorProfileRepository.save(profile);
        } else {
            profile.setBio(cleanBio);
            profile.setHourlyRate(rate);
        }
        profile.getSubjects().clear();
        profile.getSubjects().addAll(subjects);
        return profile;
    }

    private BigDecimal parseRate(String text) {
        try {
            BigDecimal rate = new BigDecimal(text.trim()).setScale(2, RoundingMode.HALF_UP);
            if (rate.signum() <= 0 || rate.compareTo(MAX_RATE) > 0) {
                throw new ValidationException("Hourly rate must be between 0.01 and 1000.");
            }
            return rate;
        } catch (NumberFormatException | NullPointerException e) {
            throw new ValidationException("Hourly rate must be a number.");
        }
    }

    private Set<Subject> loadSubjects(String[] subjectIds) {
        if (subjectIds == null || subjectIds.length == 0) {
            throw new ValidationException("Choose at least one subject.");
        }
        Set<Subject> subjects = new HashSet<>();
        for (String id : subjectIds) {
            Subject subject;
            try {
                subject = subjectRepository.findById(Long.valueOf(id));
            } catch (NumberFormatException e) {
                subject = null;
            }
            if (subject == null) {
                throw new ValidationException("Unknown subject.");
            }
            subjects.add(subject);
        }
        return subjects;
    }
    public List<TutorProfile> listPending() {
        return tutorProfileRepository.findPending();
    }

    public void approve(Long adminId, Long profileId) {
        User admin = userRepository.findById(adminId);
        if (admin == null || admin.getRole() != Role.ADMIN) {
            throw new ValidationException("Only an admin can approve tutors.");
        }
        TutorProfile profile = (profileId == null) ? null : tutorProfileRepository.findById(profileId);
        if (profile == null) {
            throw new ValidationException("Tutor profile not found.");
        }
        profile.setApproved(true);
    }
    public List<TutorProfile> search(String subjectIdText, String dayText) {
        Long subjectId;
        try {
            subjectId = Long.valueOf(subjectIdText);
        } catch (NumberFormatException e) {
            throw new ValidationException("Choose a subject.");
        }
        if (subjectRepository.findById(subjectId) == null) {
            throw new ValidationException("Unknown subject.");
        }

        DayOfWeek day = null;
        if (dayText != null && !dayText.isBlank()) {
            try {
                day = DayOfWeek.valueOf(dayText);
            } catch (IllegalArgumentException e) {
                throw new ValidationException("Choose a valid day.");
            }
        }
        return tutorProfileRepository.searchApproved(subjectId, day);
    }

    public List<TutorDto> searchForApi(String subjectIdText, String subjectName, String dayText) {
        boolean noId = subjectIdText == null || subjectIdText.isBlank();
        if (noId && subjectName != null && !subjectName.isBlank()) {
            List<Subject> matches = subjectRepository.findByNamePrefix(subjectName.trim());
            if (matches.isEmpty()) {
                throw new ValidationException("Unknown subject.");
            }
            subjectIdText = String.valueOf(matches.get(0).getId());
        }
        return search(subjectIdText, dayText).stream().map(TutorDto::from).toList();
    }

    public TutorDto getApprovedForApi(Long profileId) {
        TutorProfile profile = (profileId == null) ? null : tutorProfileRepository.findApprovedWithSubjects(profileId);
        if (profile == null) {
            throw new NotFoundException("Tutor not found.");
        }
        return TutorDto.from(profile);
    }
}
