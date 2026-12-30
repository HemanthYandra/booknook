package com.hemanth.booknook.service;

import com.hemanth.booknook.entity.ReadingList;
import java.util.List;

public interface ReadingListService {
    List<ReadingList> getMyReadingList(String userEmail);

    ReadingList addOrUpdateStatus(String userEmail, Long bookId, String status);

    void removeBook(String userEmail, Long bookId);
}