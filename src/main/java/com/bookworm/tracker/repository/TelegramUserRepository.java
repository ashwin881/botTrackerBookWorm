package com.bookworm.tracker.repository;

import com.bookworm.tracker.model.TelegramUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TelegramUserRepository
        extends JpaRepository<TelegramUser, Long> {

    Optional<TelegramUser> findByChatId(Long chatId);

    List<TelegramUser> findByChatIdIsNotNull();

    long countByChatIdIsNotNull();
}