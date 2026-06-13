package com.bookworm.tracker.controller;

import com.bookworm.tracker.dto.BookwormStats;
import com.bookworm.tracker.service.BookwormApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class BookwormController {

    private final BookwormApiService
            bookwormApiService;

    @GetMapping("/api/bookworm/count")
    public BookwormStats getCount() {

        return bookwormApiService
                .fetchStats();
    }
}