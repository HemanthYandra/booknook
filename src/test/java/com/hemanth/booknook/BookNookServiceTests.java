package com.hemanth.booknook;

import com.hemanth.booknook.entity.Book;
import com.hemanth.booknook.entity.Genre;
import com.hemanth.booknook.entity.Review;
import com.hemanth.booknook.entity.User;
import com.hemanth.booknook.exception.ConflictException;
import com.hemanth.booknook.exception.NotFoundException;
import com.hemanth.booknook.model.BookModel;
import com.hemanth.booknook.model.GenreModel;
import com.hemanth.booknook.model.ReviewModel;
import com.hemanth.booknook.model.UserModel;
import com.hemanth.booknook.repository.BookRepository;
import com.hemanth.booknook.repository.GenreRepository;
import com.hemanth.booknook.repository.ReadingListRepository;
import com.hemanth.booknook.repository.ReviewRepository;
import com.hemanth.booknook.repository.UserRepository;
import com.hemanth.booknook.service.JwtService;
import com.hemanth.booknook.service.impl.BookServiceImpl;
import com.hemanth.booknook.service.impl.GenreServiceImpl;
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
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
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
    private ReadingListRepository readingListRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private BookServiceImpl bookService;
    @InjectMocks
    private GenreServiceImpl genreService;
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

    // 2. Asking for a missing book throws NotFoundException
    @Test
    void getBookById_missingBook_throwsNotFoundException() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> bookService.getBookById(99L));
        assertTrue(ex.getMessage().contains("Book not found"));
    }

    // 3. Signing up with a used email throws ConflictException
    @Test
    void register_usedEmail_throwsConflictException() {
        UserModel model = new UserModel();
        model.setName("Hemanth");
        model.setEmail("hemanth@example.com");
        model.setPassword("secret");

        when(userRepository.findByEmail("hemanth@example.com")).thenReturn(Optional.of(new User()));

        assertThrows(ConflictException.class, () -> userService.register(model));
    }

    // 4. A rating of 6 throws IllegalArgumentException
    @Test
    void addReview_ratingSix_throwsIllegalArgumentException() {
        ReviewModel model = new ReviewModel();
        model.setRating(6);

        assertThrows(IllegalArgumentException.class, () -> reviewService.addReview("hemanth@example.com", 1L, model));
    }

    // 5. A second review of the same book throws ConflictException
    @Test
    void addReview_duplicateReview_throwsConflictException() {
        User user = new User();
        user.setId(1L);
        Book book = new Book();
        book.setId(1L);
        ReviewModel model = new ReviewModel();
        model.setRating(4);

        when(userRepository.findByEmail("hemanth@example.com")).thenReturn(Optional.of(user));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(reviewRepository.findByUserIdAndBookId(1L, 1L)).thenReturn(Optional.of(new Review()));

        assertThrows(ConflictException.class, () -> reviewService.addReview("hemanth@example.com", 1L, model));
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

    // 7. Deleting a book removes its reviews, reading list entries, and the book
    // itself
    @Test
    void deleteBook_existingBook_deletesRelatedDataAndBook() {
        Book book = new Book();
        book.setId(1L);
        List<Review> reviews = List.of(new Review());

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(reviewRepository.findByBookId(1L)).thenReturn(reviews);

        bookService.deleteBook(1L);

        verify(reviewRepository).deleteAll(reviews);
        verify(readingListRepository).deleteByBookId(1L);
        verify(bookRepository).delete(book);
    }

    // 8. Deleting a missing book throws NotFoundException
    @Test
    void deleteBook_missingBook_throwsNotFoundException() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> bookService.deleteBook(99L));
        verify(reviewRepository, never()).deleteAll(any());
        verify(readingListRepository, never()).deleteByBookId(any());
        verify(bookRepository, never()).delete(any());
    }

    // 9. Padded duplicate genre name is trimmed before duplicate check
    @Test
    void addGenre_paddedDuplicate_throwsConflictException() {
        GenreModel model = new GenreModel();
        model.setName("  Fantasy  ");

        when(genreRepository.findByNameIgnoreCase("Fantasy")).thenReturn(Optional.of(new Genre("Fantasy")));

        assertThrows(ConflictException.class, () -> genreService.addGenre(model));
        verify(genreRepository, never()).save(any(Genre.class));
    }

    // 10. Getting reviews for a missing book throws NotFoundException
    @Test
    void getReviewsForBook_missingBook_throwsNotFoundException() {
        when(bookRepository.existsById(99L)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> reviewService.getReviewsForBook(99L));
        verify(reviewRepository, never()).findByBookId(any());
    }

    // 11. Resolving genres uses a single batch lookup and batch save
    @Test
    void addBook_resolvesGenresInBatch() {
        BookModel model = new BookModel();
        model.setTitle("Dune");
        model.setAuthor("Frank Herbert");
        model.setGenres(Set.of("Sci-Fi", " Classic "));

        Genre existing = new Genre("Sci-Fi");
        when(genreRepository.findByNameInIgnoreCase(Set.of("Sci-Fi", "Classic")))
                .thenReturn(List.of(existing));
        when(genreRepository.saveAll(anyList()))
                .thenAnswer(inv -> inv.getArgument(0));
        when(bookRepository.save(any(Book.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Book saved = bookService.addBook(model);

        assertEquals(2, saved.getGenres().size());
        verify(genreRepository, times(1)).findByNameInIgnoreCase(Set.of("Sci-Fi", "Classic"));
        verify(genreRepository, times(1)).saveAll(anyList());
        verify(genreRepository, never()).findByNameIgnoreCase(anyString());
    }
}