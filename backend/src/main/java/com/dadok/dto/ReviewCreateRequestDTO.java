package com.dadok.dto;

public record ReviewCreateRequestDTO(BookCreateRequestDTO book, String writer, String oneLineReview, int rating, String content, boolean spoiler) {
}
