package com.hemanth.booknook.controller;

import com.hemanth.booknook.entity.Review;
import com.hemanth.booknook.model.ReviewModel;
import com.hemanth.booknook.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books/{bookId}/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    public Review addReview(
            @PathVariable Long bookId,
            @Valid @RequestBody ReviewModel model,
            Authentication authentication) {
        return reviewService.addReview(authentication.getName(), bookId, model);
    }

    @GetMapping
    public List<Review> getReviewsForBook(@PathVariable Long bookId) {
        return reviewService.getReviewsForBook(bookId);
    }
}