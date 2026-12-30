package com.hemanth.booknook.service.impl;

import com.hemanth.booknook.entity.Book;
import com.hemanth.booknook.entity.ReadingList;
import com.hemanth.booknook.entity.User;
import com.hemanth.booknook.exception.NotFoundException;
import com.hemanth.booknook.repository.BookRepository;
import com.hemanth.booknook.repository.ReadingListRepository;
import com.hemanth.booknook.repository.UserRepository;
import com.hemanth.booknook.service.ReadingListService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReadingListServiceImpl implements ReadingListService {

    private final ReadingListRepository readingListRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    public ReadingListServiceImpl(
            ReadingListRepository readingListRepository,
            UserRepository userRepository,
            BookRepository bookRepository) {
        this.readingListRepository = readingListRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
    }

    @Override
    public List<ReadingList> getMyReadingList(String userEmail) {
        User user = findUserByEmail(userEmail);
        return readingListRepository.findByUserId(user.getId());
    }

    @Override
    public ReadingList addOrUpdateStatus(String userEmail, Long bookId, String status) {
        String normalized = status.trim().toUpperCase();
        if (!normalized.equals("READING") && !normalized.equals("FINISHED")) {
            throw new IllegalArgumentException("Status must be READING or FINISHED");
        }

        User user = findUserByEmail(userEmail);
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new NotFoundException("Book not found with id: " + bookId));

        ReadingList entry = readingListRepository.findByUserIdAndBookId(user.getId(), bookId)
                .orElseGet(() -> {
                    ReadingList r = new ReadingList();
                    r.setUser(user);
                    r.setBook(book);
                    return r;
                });

        entry.setStatus(normalized);
        return readingListRepository.save(entry);
    }

    @Override
    public void removeBook(String userEmail, Long bookId) {
        User user = findUserByEmail(userEmail);
        ReadingList entry = readingListRepository.findByUserIdAndBookId(user.getId(), bookId)
                .orElseThrow(() -> new NotFoundException("Book is not in your reading list"));
        readingListRepository.delete(entry);
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }
}