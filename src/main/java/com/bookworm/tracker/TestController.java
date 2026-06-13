package com.bookworm.tracker;

import com.bookworm.tracker.service.BookwormApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class TestController {

    private final BookwormApiService apiService;

    @GetMapping("/test")
    public String test() {

        return apiService
                .fetchStats().toString();
    }
}