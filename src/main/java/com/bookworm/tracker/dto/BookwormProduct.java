package com.bookworm.tracker.dto;

public record BookwormProduct(
        Long id,
        String name,
        String slug,
        String imageUrl
) {
}