package com.bookworm.tracker.service;

import com.bookworm.tracker.dto.BookwormStats;
import com.bookworm.tracker.model.TrackerState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrackerScheduler {

    private final BookwormApiService bookwormApiService;
    private final TelegramService telegramService;
    private final TrackerState state;

    @Scheduled(
            initialDelayString = "${bookworm.poll.initial.delay.ms:5000}",
            fixedDelayString = "${bookworm.poll.interval.ms:3600000}"
    )
    public void checkSciFiCount() {

        BookwormStats result = bookwormApiService.fetchStats();

        if (result == null) {
            log.warn("Bookworm API returned null");
            return;
        }

        int currentCount = result.count();
        int previousCount = state.getLastKnownCount();

        log.info(
                "Current count={} Previous count={}",
                currentCount,
                previousCount
        );

        // First run
        if (previousCount == -1) {

            state.setLastKnownCount(currentCount);

            log.info(
                    "Baseline count initialized to {}",
                    currentCount
            );
            telegramService.sendMessageToLinkedUsers(
                    "📚 Initial Science Fiction count: <b>%d</b>".formatted(currentCount)
            );
            return;
        }

        // New books added
        if (currentCount > previousCount) {

            int added = currentCount - previousCount;

            String message =
                    "📚 <b>Bookworm Science Fiction Update</b>\n\n" +
                            "New books added: <b>+" + added + "</b>\n" +
                            "Count changed from <b>" + previousCount +
                            "</b> to <b>" + currentCount + "</b>";

            int recipients =
                    telegramService.sendMessageToLinkedUsers(message);

            log.info(
                    "Sent notification to {} users. Added={}",
                    recipients,
                    added
            );
        }
        else if (currentCount < previousCount) {

            log.info(
                    "Count decreased from {} to {}",
                    previousCount,
                    currentCount
            );
        }
        else {
            telegramService.sendMessageToLinkedUsers(
                    "No change in count: <b>%d</b>".formatted(currentCount)
            );
            log.info("No change in count");
        }

        state.setLastKnownCount(currentCount);
    }
}