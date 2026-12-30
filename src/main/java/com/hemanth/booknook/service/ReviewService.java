package com.hemanth.booknook.service;

import com.hemanth.booknook.entity.Review;
import com.hemanth.booknook.model.ReviewModel;
import java.util.List;

public interface ReviewService {
    Review addReview(String userEmail, Long bookId, ReviewModel model);

    List<Review> getReviewsForBook(Long bookId);
}