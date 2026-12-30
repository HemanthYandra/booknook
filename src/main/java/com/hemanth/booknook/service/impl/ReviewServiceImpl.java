package com.hemanth.booknook.service.impl;

import com.hemanth.booknook.entity.Book;
import com.hemanth.booknook.entity.Review;
import com.hemanth.booknook.entity.User;
import com.hemanth.booknook.exception.ConflictException;
import com.hemanth.booknook.exception.NotFoundException;
import com.hemanth.booknook.model.ReviewModel;
import com.hemanth.booknook.repository.BookRepository;
import com.hemanth.booknook.repository.ReviewRepository;
import com.hemanth.booknook.repository.UserRepository;
import com.hemanth.booknook.service.ReviewService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public ReviewServiceImpl(
            ReviewRepository reviewRepository,
            BookRepository bookRepository,
            UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public Review addReview(String userEmail, Long bookId, ReviewModel model) {
        if (model.getRating() == null || model.getRating() < 1 || model.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new NotFoundException("User not found"));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new NotFoundException("Book not found with id: " + bookId));

        if (reviewRepository.findByUserIdAndBookId(user.getId(), bookId).isPresent()) {
            throw new ConflictException("You have already reviewed this book");
        }

        Review review = new Review();
        review.setUser(user);
        review.setBook(book);
        review.setRating(model.getRating());
        review.setComment(model.getComment());
        Review saved = reviewRepository.save(review);

        updateAverageRating(book);
        return saved;
    }

    @Override
    public List<Review> getReviewsForBook(Long bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw new NotFoundException("Book not found with id: " + bookId);
        }
        return reviewRepository.findByBookId(bookId);
    }

    private void updateAverageRating(Book book) {
        List<Review> reviews = reviewRepository.findByBookId(book.getId());
        double avg = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
        book.setAverageRating(avg);
        bookRepository.save(book);
    }
}