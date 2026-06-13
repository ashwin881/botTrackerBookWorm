package com.bookworm.tracker.service;

import com.bookworm.tracker.config.AppConfig;
import com.bookworm.tracker.dto.TelegramWebhookResult;
import com.bookworm.tracker.model.TelegramUser;
import com.bookworm.tracker.repository.TelegramUserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelegramAccountService {

    private final AppConfig appConfig;
    private final TelegramUserRepository telegramUserRepository;
    private final TelegramService telegramService;



    public TelegramWebhookResult processWebhookUpdate(JsonNode update) {

        JsonNode message = update.path("message");

        if (message.isMissingNode()) {
            return new TelegramWebhookResult(
                    false,
                    false,
                    "No message"
            );
        }

        long chatId =
                message.path("chat")
                        .path("id")
                        .asLong();

        long telegramUserId =
                message.path("from")
                        .path("id")
                        .asLong();

        String username =
                message.path("from")
                        .path("username")
                        .asText("");

        String firstName =
                message.path("from")
                        .path("first_name")
                        .asText("");

        TelegramUser user =
                telegramUserRepository
                        .findByChatId(chatId)
                        .orElse(new TelegramUser());

        user.setTelegramUserId(telegramUserId);
        user.setUsername(username);
        user.setFirstName(firstName);
        user.setLinkedAt(LocalDateTime.now());
        user.setChatId(chatId);
        telegramUserRepository.save(user);

        telegramService.sendMessageToChatId(
                chatId,
                "✅ You are now subscribed to Bookworm Sci-Fi notifications."
        );

        return new TelegramWebhookResult(
                true,
                true,
                "Subscription successful"
        );
    }

    public long countLinkedUsers() {
        return telegramUserRepository.countByChatIdIsNotNull();
    }

    public void validateWebhookSecret(String webhookSecretHeader) {
        if (!StringUtils.hasText(appConfig.getTelegramWebhookSecret())) {
            return;
        }

        if (!StringUtils.hasText(webhookSecretHeader)
                || !MessageDigest.isEqual(
                appConfig.getTelegramWebhookSecret().getBytes(StandardCharsets.UTF_8),
                webhookSecretHeader.getBytes(StandardCharsets.UTF_8)
        )) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Telegram webhook secret.");
        }
    }



    private String resolveFirstName(String existing, String candidate) {
        if (StringUtils.hasText(candidate)) {
            return candidate;
        }
        if (StringUtils.hasText(existing)) {
            return existing;
        }
        return "TelegramUser";
    }

    private String textOrNull(String value) {
        return StringUtils.hasText(value) ? value : null;
    }

}