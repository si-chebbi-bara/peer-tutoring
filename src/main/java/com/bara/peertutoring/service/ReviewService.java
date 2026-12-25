package com.bara.peertutoring.service;

import com.bara.peertutoring.dto.ReviewDto;
import com.bara.peertutoring.entity.Review;
import com.bara.peertutoring.entity.SessionStatus;
import com.bara.peertutoring.entity.TutoringSession;
import com.bara.peertutoring.repository.ReviewRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.List;

@Stateless
public class ReviewService {

    @Inject
    private ReviewRepository reviewRepository;

    @Inject
    private SessionService sessionService;

    public TutoringSession sessionToReview(Long studentId, Long sessionId) {
        TutoringSession session = sessionService.assertParticipant(sessionId, studentId);
        if (!session.getStudent().getId().equals(studentId)) {
            throw new ForbiddenException("Only the student can review this session.");
        }
        if (session.getStatus() != SessionStatus.COMPLETED) {
            throw new ValidationException("You can only review a completed session.");
        }
        if (reviewRepository.existsForSession(sessionId)) {
            throw new ConflictException("You already reviewed this session.");
        }
        return session;
    }

    public Review create(Long studentId, Long sessionId, String ratingText, String comment) {
        TutoringSession session = sessionToReview(studentId, sessionId);

        int rating;
        try {
            rating = Integer.parseInt(ratingText);
        } catch (NumberFormatException e) {
            throw new ValidationException("Choose a rating from 1 to 5.");
        }
        if (rating < 1 || rating > 5) {
            throw new ValidationException("Choose a rating from 1 to 5.");
        }

        String text = comment == null ? "" : comment.trim();
        if (text.length() > 1000) {
            throw new ValidationException("Comment is too long (max 1000 characters).");
        }

        Review review = new Review(session, rating, text);
        reviewRepository.save(review);
        return review;
    }

    public List<Long> reviewedSessionIds(Long studentId) {
        return reviewRepository.findReviewedSessionIds(studentId);
    }

    public ReviewDto createForApi(Long studentId, Long sessionId, String ratingText, String comment) {
        return ReviewDto.from(create(studentId, sessionId, ratingText, comment));
    }
}
