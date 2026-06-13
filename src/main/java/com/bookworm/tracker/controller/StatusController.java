package com.bookworm.tracker.controller;

import com.bookworm.tracker.dto.BookwormStats;
import com.bookworm.tracker.model.TrackerState;
import com.bookworm.tracker.service.BookwormApiService;
import com.bookworm.tracker.service.TelegramAccountService;
import com.bookworm.tracker.service.TelegramService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class StatusController {

    private final TrackerState state;
    private final BookwormApiService bookwormApiService;
    private final TelegramAccountService telegramAccountService;
    private final TelegramService telegramService;

    /** Health check endpoint — required by Render to keep the service alive */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "UP");
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("lastKnownCount", state.getLastKnownCount());
        body.put("lastCheckedAt", state.getLastCheckedAt());
        body.put("lastAlertSentAt", state.getLastAlertSentAt());
        body.put("linkedTelegramUsers", telegramAccountService.countLinkedUsers());
        return ResponseEntity.ok(body);
    }

    /** Manually trigger a scrape & comparison (useful for testing) */
    @PostMapping("/check-now")
    public ResponseEntity<Map<String, Object>> checkNow() {

        Map<String, Object> body =
                new LinkedHashMap<>();

        try {

            BookwormStats stats =
                    bookwormApiService.fetchStats();

            body.put(
                    "count",
                    stats.count()
            );

            body.put(
                    "previousCount",
                    state.getLastKnownCount()
            );

            body.put(
                    "message",
                    "API fetch successful"
            );

        } catch (Exception ex) {

            body.put(
                    "message",
                    "Could not fetch Bookworm API"
            );

            body.put(
                    "error",
                    ex.getMessage()
            );
        }

        return ResponseEntity.ok(body);
    }

    /** Send a test Telegram message to verify credentials */
    @PostMapping("/test-telegram")
    public ResponseEntity<Map<String, Object>> testTelegram() {
        int recipients = telegramService.sendMessageToLinkedUsers(
                "✅ <b>Test message from Bookworm Tracker</b>\nYour Telegram integration is working!"
        );
        return ResponseEntity.ok(Map.of(
                "message", "Test message processed",
                "linkedRecipients", recipients
        ));
    }
}
