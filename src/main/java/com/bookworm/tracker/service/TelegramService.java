package com.bookworm.tracker.service;

import com.bookworm.tracker.config.AppConfig;
import com.bookworm.tracker.model.TelegramUser;
import com.bookworm.tracker.repository.TelegramUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelegramService {


    private static final String TELEGRAM_API =
            "https://api.telegram.org/bot{token}/sendMessage";

    private final AppConfig appConfig;
    private final TelegramUserRepository telegramUserRepository;

    private final RestTemplate restTemplate =
            new RestTemplate();

    public int sendMessageToLinkedUsers(String text) {

        List<TelegramUser> users =
                telegramUserRepository.findByChatIdIsNotNull();

        if (users.isEmpty()) {

            log.info(
                    "No linked Telegram chats found; skipping notification broadcast."
            );

            return 0;
        }

        int sentCount = 0;

        for (TelegramUser user : users) {

            if (user.getChatId() == null) {
                continue;
            }

            sendMessageToChatId(
                    user.getChatId(),
                    text
            );

            sentCount++;
        }

        return sentCount;
    }

    public void sendMessageToChatId(
            Long chatId,
            String text) {

        if (chatId == null) {

            log.warn(
                    "Cannot send Telegram message because chatId is null."
            );

            return;
        }

        if (!StringUtils.hasText(
                appConfig.getTelegramBotToken())) {

            log.warn(
                    "telegram.bot.token is not configured."
            );

            return;
        }

        try {

            String url =
                    UriComponentsBuilder
                            .fromUriString(TELEGRAM_API)
                            .queryParam(
                                    "chat_id",
                                    chatId
                            )
                            .queryParam(
                                    "text",
                                    text
                            )
                            .queryParam(
                                    "parse_mode",
                                    "HTML"
                            )
                            .buildAndExpand(
                                    appConfig.getTelegramBotToken()
                            )
                            .toUriString();

            String response =
                    restTemplate.getForObject(
                            url,
                            String.class
                    );

            log.info(
                    "Telegram response for chat {} : {}",
                    chatId,
                    response
            );

        } catch (Exception ex) {

            log.error(
                    "Failed to send Telegram message to chat {}",
                    chatId,
                    ex
            );
        }
    }


}
