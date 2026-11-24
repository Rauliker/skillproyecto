package com.skillswap.service;

import com.skillswap.dto.request.ReviewRequest;
import com.skillswap.dto.response.ReviewResponse;
import com.skillswap.entity.ExchangeStatus;
import com.skillswap.entity.Review;
import com.skillswap.entity.User;
import com.skillswap.exception.BusinessException;
import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.repository.ExchangeRepository;
import com.skillswap.repository.ReviewRepository;
import com.skillswap.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final ExchangeRepository exchangeRepository;
    private final UserRepository userRepository;
    private final AuthService authService;

    @Transactional
    public ReviewResponse create(ReviewRequest request) {
        if (request.rating() < 1 || request.rating() > 5)
            throw new BusinessException("La puntuación debe estar entre 1 y 5");
        User reviewer = authService.getAuthenticatedUser();
        var exchange = exchangeRepository.findById(request.exchangeId())
                .orElseThrow(() -> new ResourceNotFoundException("Intercambio no encontrado"));
        if (exchange.getStatus() != ExchangeStatus.COMPLETED)
            throw new BusinessException("Solo se puede valorar un intercambio completado");
        boolean participant = exchange.getRequester().getId().equals(reviewer.getId()) ||
                exchange.getReceiver().getId().equals(reviewer.getId());
        if (!participant)
            throw new BusinessException("Solo los participantes pueden valorar");
        User reviewed = userRepository.findById(request.reviewedUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario valorado no encontrado"));
        Long otherId = exchange.getRequester().getId().equals(reviewer.getId())
                ? exchange.getReceiver().getId() : exchange.getRequester().getId();
        if (!reviewed.getId().equals(otherId))
            throw new BusinessException("Solo puedes valorar al otro participante");
        if (reviewRepository.existsByExchangeAndReviewer(exchange, reviewer))
            throw new BusinessException("Ya has realizado una valoración para este intercambio");
        Review review = new Review();
        review.setExchange(exchange); review.setReviewer(reviewer); review.setReviewedUser(reviewed);
        review.setRating(request.rating()); review.setComment(request.comment());
        return ReviewResponse.from(reviewRepository.save(review));
    }
    public ReviewResponse get(Long id) {
        return ReviewResponse.from(reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Valoración no encontrada")));
    }
}
