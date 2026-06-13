package com.bookworm.tracker.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Value("${telegram.bot.token:}")
    private String telegramBotToken;

    @Value("${telegram.bot.username:}")
    private String telegramBotUsername;

    @Value("${telegram.webhook.secret:}")
    private String telegramWebhookSecret;

    @Value("${telegram.login.max-age-seconds:300}")
    private long telegramLoginMaxAgeSeconds;

    @Value("${bookworm.scrape.url:https://thebookworm.co.in/category/scince-fiction}")
    private String scrapeUrl;

    @Value("${bookworm.api.url:}")
    private String bookwormApiUrl;

    @Value("${bookworm.api.count-json-pointer:/count}")
    private String bookwormApiCountJsonPointer;

    @Value("${bookworm.scraper.mode:API_WITH_SELENIUM_FALLBACK}")
    private String bookwormScraperMode;

    // Polling interval in milliseconds (default: 1 hour)
    @Value("${bookworm.poll.interval.ms:3600000}")
    private long pollIntervalMs;

    public String getTelegramBotToken() {
        return telegramBotToken;
    }

    public String getTelegramBotUsername() {
        return telegramBotUsername;
    }

    public String getTelegramWebhookSecret() {
        return telegramWebhookSecret;
    }

    public long getTelegramLoginMaxAgeSeconds() {
        return telegramLoginMaxAgeSeconds;
    }

    public String getScrapeUrl() {
        return scrapeUrl;
    }

    public String getBookwormApiUrl() {
        return bookwormApiUrl;
    }

    public String getBookwormApiCountJsonPointer() {
        return bookwormApiCountJsonPointer;
    }

    public String getBookwormScraperMode() {
        return bookwormScraperMode;
    }

    public long getPollIntervalMs() {
        return pollIntervalMs;
    }
    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}
