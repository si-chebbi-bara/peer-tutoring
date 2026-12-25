package com.bara.peertutoring.dto;

import com.bara.peertutoring.entity.Review;

public record ReviewDto(Long id, Long sessionId, int rating, String comment) {

    public static ReviewDto from(Review r) {
        return new ReviewDto(r.getId(), r.getSession().getId(), r.getRating(), r.getComment());
    }
}
