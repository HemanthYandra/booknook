package com.hemanth.booknook.service;

import com.hemanth.booknook.entity.Book;
import com.hemanth.booknook.model.BookModel;
import java.util.List;

public interface BookService {
    List<Book> getBooks(String title, String author, String genre, Double rating);

    Book getBookById(Long id);

    Book addBook(BookModel model);

    Book updateBook(Long id, BookModel model);

    void deleteBook(Long id);
}