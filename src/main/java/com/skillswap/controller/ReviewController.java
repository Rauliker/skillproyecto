package com.skillswap.controller;

import com.skillswap.dto.request.ReviewRequest;
import com.skillswap.dto.response.ReviewResponse;
import com.skillswap.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;

    @PostMapping("/api/v1/reviews")
    public ResponseEntity<ReviewResponse> create(@Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewService.create(request));
    }
    @GetMapping("/api/v1/reviews/{id}")
    public ReviewResponse get(@PathVariable Long id) { return reviewService.get(id); }
}
