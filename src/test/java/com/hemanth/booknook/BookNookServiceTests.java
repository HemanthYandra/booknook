package com.hemanth.booknook;

import com.hemanth.booknook.entity.Book;
import com.hemanth.booknook.entity.Review;
import com.hemanth.booknook.entity.User;
import com.hemanth.booknook.model.BookModel;
import com.hemanth.booknook.model.ReviewModel;
import com.hemanth.booknook.model.UserModel;
import com.hemanth.booknook.repository.BookRepository;
import com.hemanth.booknook.repository.GenreRepository;
import com.hemanth.booknook.repository.ReviewRepository;
import com.hemanth.booknook.repository.UserRepository;
import com.hemanth.booknook.service.JwtService;
import com.hemanth.booknook.service.impl.BookServiceImpl;
import com.hemanth.booknook.service.impl.ReviewServiceImpl;
import com.hemanth.booknook.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookNookServiceTests {

    @Mock
    private BookRepository bookRepository;
    @Mock
    private GenreRepository genreRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private BookServiceImpl bookService;
    @InjectMocks
    private UserServiceImpl userService;
    @InjectMocks
    private ReviewServiceImpl reviewService;

    // 1. Adding a book saves it
    @Test
    void addBook_savesAndReturnsBook() {
        BookModel model = new BookModel();
        model.setTitle("Dune");
        model.setAuthor("Frank Herbert");

        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        Book saved = bookService.addBook(model);

        assertEquals("Dune", saved.getTitle());
        verify(bookRepository).save(any(Book.class));
    }

    // 2. Asking for a missing book gives a clear error
    @Test
    void getBookById_missingBook_throwsError() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> bookService.getBookById(99L));
        assertTrue(ex.getMessage().contains("Book not found"));
    }

    // 3. Signing up with a used email is rejected
    @Test
    void register_usedEmail_throwsError() {
        UserModel model = new UserModel();
        model.setName("Hemanth");
        model.setEmail("hemanth@example.com");
        model.setPassword("secret");

        when(userRepository.findByEmail("hemanth@example.com")).thenReturn(Optional.of(new User()));

        assertThrows(RuntimeException.class, () -> userService.register(model));
    }

    // 4. A rating of 6 is rejected
    @Test
    void addReview_ratingSix_throwsError() {
        ReviewModel model = new ReviewModel();
        model.setRating(6);

        assertThrows(RuntimeException.class, () -> reviewService.addReview("hemanth@example.com", 1L, model));
    }

    // 5. A second review of the same book is rejected
    @Test
    void addReview_duplicateReview_throwsError() {
        User user = new User();
        user.setId(1L);
        Book book = new Book();
        book.setId(1L);
        ReviewModel model = new ReviewModel();
        model.setRating(4);

        when(userRepository.findByEmail("hemanth@example.com")).thenReturn(Optional.of(user));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(reviewRepository.findByUserIdAndBookId(1L, 1L)).thenReturn(Optional.of(new Review()));

        assertThrows(RuntimeException.class, () -> reviewService.addReview("hemanth@example.com", 1L, model));
    }

    // 6. The average of ratings 4 and 5 is 4.5
    @Test
    void addReview_updatesAverageRatingTo4Point5() {
        User user = new User();
        user.setId(2L);
        Book book = new Book();
        book.setId(1L);
        ReviewModel model = new ReviewModel();
        model.setRating(5);

        Review r1 = new Review();
        r1.setRating(4);
        Review r2 = new Review();
        r2.setRating(5);

        when(userRepository.findByEmail("reader2@example.com")).thenReturn(Optional.of(user));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(reviewRepository.findByUserIdAndBookId(2L, 1L)).thenReturn(Optional.empty());
        when(reviewRepository.save(any(Review.class))).thenAnswer(inv -> inv.getArgument(0));
        when(reviewRepository.findByBookId(1L)).thenReturn(List.of(r1, r2));

        reviewService.addReview("reader2@example.com", 1L, model);

        assertEquals(4.5, book.getAverageRating());
    }
}