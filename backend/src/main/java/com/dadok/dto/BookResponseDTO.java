package com.dadok.dto;

import com.dadok.entity.Book;

import java.time.LocalDate;

public record BookResponseDTO(Long id, String title, String author, String isbn, String publisher, LocalDate publishedDate, String description, String thumbnailUrl) {
    public static BookResponseDTO from(Book book) {
        return new BookResponseDTO(book.getId(), book.getTitle(), book.getAuthor(), book.getIsbn(), book.getPublisher(), book.getPublishedDate(), book.getDescription(), book.getThumbnailUrl());
    }
}
