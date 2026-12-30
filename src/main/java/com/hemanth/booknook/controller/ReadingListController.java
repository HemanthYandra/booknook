package com.hemanth.booknook.controller;

import com.hemanth.booknook.entity.ReadingList;
import com.hemanth.booknook.model.ReadingListModel;
import com.hemanth.booknook.service.ReadingListService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reading-list")
public class ReadingListController {

    private final ReadingListService readingListService;

    public ReadingListController(ReadingListService readingListService) {
        this.readingListService = readingListService;
    }

    @GetMapping
    public List<ReadingList> getMyReadingList(Authentication authentication) {
        return readingListService.getMyReadingList(authentication.getName());
    }

    @PutMapping("/{bookId}")
    public ReadingList addOrUpdateStatus(
            @PathVariable Long bookId,
            @Valid @RequestBody ReadingListModel model,
            Authentication authentication) {
        return readingListService.addOrUpdateStatus(authentication.getName(), bookId, model.getStatus());
    }

    @DeleteMapping("/{bookId}")
    public void removeBook(@PathVariable Long bookId, Authentication authentication) {
        readingListService.removeBook(authentication.getName(), bookId);
    }
}