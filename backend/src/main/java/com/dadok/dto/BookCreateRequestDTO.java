package com.dadok.dto;

import java.time.LocalDate;

public record BookCreateRequestDTO(String title, String author, String isbn, String publisher, LocalDate publishedDate, String description, String thumbnailUrl) {
}
