package com.bookworm.tracker.service;

import com.bookworm.tracker.dto.BookwormProduct;
import com.bookworm.tracker.dto.BookwormStats;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookwormApiService {

    private final ObjectMapper objectMapper;

    private final RestClient restClient = RestClient.builder()
            .defaultHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/136.0.0.0 Safari/537.36")
            .defaultHeader("Referer", "https://thebookworm.co.in/category/scince-fiction")
            .defaultHeader("Origin", "https://thebookworm.co.in")
            .defaultHeader("Accept", "application/json, text/plain, */*")
            .defaultHeader("Accept-Language", "en-US,en;q=0.9")
            .defaultHeader("Sec-Fetch-Site", "same-origin")
            .defaultHeader("Sec-Fetch-Mode", "cors")
            .defaultHeader("Sec-Fetch-Dest", "empty")
            .build();

    @Value("${bookworm.api.base-url:https://thebookworm.co.in}")
    private String baseUrl;

    public BookwormStats fetchStats() {

        try {

            String response =
                    restClient.get()
                            .uri(
                                    baseUrl
                                            + "/api/layout/category"
                                            + "?url=scince-fiction"
                                            + "&includeTagDetails=true"
                                            + "&storeId=5382"
                                            + "&orderType=DELIVERY"
                                            + "&includeCategory=false"
                            )
                            .retrieve()
                            .body(String.class);

            JsonNode root =
                    objectMapper.readTree(response);

            JsonNode collection =
                    root.at("/data/page/layouts/0/value/collection");

            int count =
                    collection.path("count")
                            .asInt();


            JsonNode productArray =
                    collection.path("products");


            log.info(
                    "Count={}",
                    count

            );

            return new BookwormStats(
                    count

            );

        } catch (Exception ex) {

            log.error(
                    "Bookworm API failed",
                    ex
            );

            throw new RuntimeException(
                    "Bookworm API failed",
                    ex
            );
        }
    }
}