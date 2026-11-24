package com.skillswap.dto.response;

import com.skillswap.entity.Review;
import java.time.LocalDateTime;

public record ReviewResponse(
        Long id, Long exchangeId, UserResponse reviewer, UserResponse reviewedUser,
        Integer rating, String comment, LocalDateTime createdAt) {
    public static ReviewResponse from(Review review) {
        return new ReviewResponse(review.getId(), review.getExchange().getId(),
                UserResponse.basic(review.getReviewer()), UserResponse.basic(review.getReviewedUser()),
                review.getRating(), review.getComment(), review.getCreatedAt());
    }
}
