package com.hemanth.booknook.service.impl;

import com.hemanth.booknook.entity.Book;
import com.hemanth.booknook.entity.Genre;
import com.hemanth.booknook.exception.NotFoundException;
import com.hemanth.booknook.model.BookModel;
import com.hemanth.booknook.repository.BookRepository;
import com.hemanth.booknook.repository.GenreRepository;
import com.hemanth.booknook.repository.ReadingListRepository;
import com.hemanth.booknook.repository.ReviewRepository;
import com.hemanth.booknook.service.BookService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final GenreRepository genreRepository;
    private final ReviewRepository reviewRepository;
    private final ReadingListRepository readingListRepository;

    public BookServiceImpl(
            BookRepository bookRepository,
            GenreRepository genreRepository,
            ReviewRepository reviewRepository,
            ReadingListRepository readingListRepository) {
        this.bookRepository = bookRepository;
        this.genreRepository = genreRepository;
        this.reviewRepository = reviewRepository;
        this.readingListRepository = readingListRepository;
    }

    @Override
    public List<Book> getBooks(String title, String author, String genre, Double rating) {
        if (title != null && !title.isBlank()) {
            return bookRepository.findByTitleContainingIgnoreCase(title);
        }
        if (author != null && !author.isBlank()) {
            return bookRepository.findByAuthorContainingIgnoreCase(author);
        }
        if (genre != null && !genre.isBlank()) {
            return bookRepository.findByGenresNameIgnoreCase(genre);
        }
        if (rating != null) {
            return bookRepository.findByAverageRatingGreaterThanEqual(rating);
        }
        return bookRepository.findAll();
    }

    @Override
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Book not found with id: " + id));
    }

    @Override
    public Book addBook(BookModel model) {
        Book book = new Book();
        book.setTitle(model.getTitle());
        book.setAuthor(model.getAuthor());
        book.setDescription(model.getDescription());
        book.setGenres(resolveGenres(model.getGenres()));
        return bookRepository.save(book);
    }

    @Override
    public Book updateBook(Long id, BookModel model) {
        Book book = getBookById(id);
        book.setTitle(model.getTitle());
        book.setAuthor(model.getAuthor());
        book.setDescription(model.getDescription());
        if (model.getGenres() != null) {
            book.setGenres(resolveGenres(model.getGenres()));
        }
        return bookRepository.save(book);
    }

    @Override
    @Transactional
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Book not found with id: " + id));
        reviewRepository.deleteAll(reviewRepository.findByBookId(id));
        readingListRepository.deleteByBookId(id);
        bookRepository.delete(book);
    }

    private Set<Genre> resolveGenres(Set<String> genreNames) {
        if (genreNames == null || genreNames.isEmpty()) {
            return new HashSet<>();
        }

        Set<String> normalized = genreNames.stream()
                .filter(name -> name != null && !name.isBlank())
                .map(String::trim)
                .collect(Collectors.toCollection(
                        () -> new TreeSet<>(String.CASE_INSENSITIVE_ORDER)));

        if (normalized.isEmpty()) {
            return new HashSet<>();
        }

        List<Genre> existingGenres = genreRepository.findByNameInIgnoreCase(normalized);
        Map<String, Genre> existingByLowerName = existingGenres.stream()
                .collect(Collectors.toMap(
                        g -> g.getName().toLowerCase(),
                        Function.identity(),
                        (a, b) -> a));

        List<Genre> toCreate = normalized.stream()
                .filter(name -> !existingByLowerName.containsKey(name.toLowerCase()))
                .map(Genre::new)
                .toList();

        Set<Genre> result = new HashSet<>(existingGenres);
        if (!toCreate.isEmpty()) {
            result.addAll(genreRepository.saveAll(toCreate));
        }

        return result;
    }
}