package com.bara.peertutoring.service;

import com.bara.peertutoring.entity.Review;
import com.bara.peertutoring.entity.SessionStatus;
import com.bara.peertutoring.entity.TutoringSession;
import com.bara.peertutoring.repository.ReviewRepository;
import com.bara.peertutoring.repository.SessionRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.List;

@Stateless
public class ReviewService {

    @Inject
    private ReviewRepository reviewRepository;

    @Inject
    private SessionRepository sessionRepository;

    public TutoringSession sessionToReview(Long studentId, Long sessionId) {
        TutoringSession session = sessionId == null ? null : sessionRepository.findById(sessionId);
        if (session == null || !session.getStudent().getId().equals(studentId)) {
            throw new ValidationException("Session not found.");
        }
        if (session.getStatus() != SessionStatus.COMPLETED) {
            throw new ValidationException("You can only review a completed session.");
        }
        if (reviewRepository.existsForSession(sessionId)) {
            throw new ValidationException("You already reviewed this session.");
        }
        return session;
    }

    public void create(Long studentId, Long sessionId, String ratingText, String comment) {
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

        reviewRepository.save(new Review(session, rating, text));
    }

    public List<Long> reviewedSessionIds(Long studentId) {
        return reviewRepository.findReviewedSessionIds(studentId);
    }
}