package com.skillswap.repository;

import com.skillswap.entity.Exchange;
import com.skillswap.entity.Review;
import com.skillswap.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByReviewedUser(User reviewedUser);
    boolean existsByExchangeAndReviewer(Exchange exchange, User reviewer);
    void deleteByExchange(Exchange exchange);
    void deleteByReviewerOrReviewedUser(User reviewer, User reviewedUser);
}
