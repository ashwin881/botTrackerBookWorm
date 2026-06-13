package com.bookworm.tracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BookwormTrackerApplication {
    public static void main(String[] args) {
        SpringApplication.run(BookwormTrackerApplication.class, args);
    }
}
