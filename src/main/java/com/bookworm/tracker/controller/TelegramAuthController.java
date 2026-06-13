package com.bookworm.tracker.controller;

import com.bookworm.tracker.dto.TelegramWebhookResult;
import com.bookworm.tracker.service.TelegramAccountService;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/telegram")
@RequiredArgsConstructor
@Slf4j
public class TelegramAuthController {

    private final TelegramAccountService telegramAccountService;

    @PostMapping("/webhook")
    public ResponseEntity<Map<String, Object>> handleWebhook(
            @RequestHeader(value = "X-Telegram-Bot-Api-Secret-Token", required = false) String webhookSecret,
            @RequestBody JsonNode update
    ) {

        log.info("Webhook received: {}", update.toPrettyString());
        telegramAccountService.validateWebhookSecret(webhookSecret);
        TelegramWebhookResult result = telegramAccountService.processWebhookUpdate(update);
        return ResponseEntity.ok(Map.of(
                "processed", result.processed(),
                "linked", result.linked(),
                "message", result.message()
        ));
    }

    @GetMapping("/link-status")
    public ResponseEntity<Map<String, Long>> linkedUserCount() {
        return ResponseEntity.ok(Map.of("linkedTelegramUsers", telegramAccountService.countLinkedUsers()));
    }
}
