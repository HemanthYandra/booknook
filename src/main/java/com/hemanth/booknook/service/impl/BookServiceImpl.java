package com.hemanth.booknook.service.impl;

import com.hemanth.booknook.entity.Book;
import com.hemanth.booknook.entity.Genre;
import com.hemanth.booknook.model.BookModel;
import com.hemanth.booknook.repository.BookRepository;
import com.hemanth.booknook.repository.GenreRepository;
import com.hemanth.booknook.repository.ReadingListRepository;
import com.hemanth.booknook.repository.ReviewRepository;
import com.hemanth.booknook.service.BookService;
import com.hemanth.booknook.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
        Set<Genre> genres = new HashSet<>();
        if (genreNames == null)
            return genres;
        for (String name : genreNames) {
            Genre genre = genreRepository.findByNameIgnoreCase(name.trim())
                    .orElseGet(() -> genreRepository.save(new Genre(name.trim())));
            genres.add(genre);
        }
        return genres;
    }
}