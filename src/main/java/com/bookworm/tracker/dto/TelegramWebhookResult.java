package com.bookworm.tracker.dto;

public record TelegramWebhookResult(
boolean processed,
 boolean linked,
 String message
)
{
}

