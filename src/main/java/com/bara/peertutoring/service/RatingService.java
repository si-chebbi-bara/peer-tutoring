package com.bara.peertutoring.service;

import com.bara.peertutoring.dto.RatingSummary;
import com.bara.peertutoring.repository.ReviewRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class RatingService {

    @Inject
    private ReviewRepository reviewRepository;

    @Transactional(Transactional.TxType.REQUIRED)
    public RatingSummary summaryForTutor(Long userId) {
        long count = reviewRepository.countForTutorUser(userId);
        Double average = (count == 0) ? null : reviewRepository.averageForTutorUser(userId);
        return new RatingSummary(average, count);
    }
}
