package com.dadok.dto;

import com.dadok.entity.Book;
import com.dadok.entity.ShelfBook;

import java.time.LocalDateTime;

// 서버 → 프론트 : 책장의 책 하나 (독서노트 응답과 같은 이름의 필드를 써서 프론트에서 같이 묶기 쉽게)
public record ShelfBookResponseDTO(
        Long id,
        String bookTitle,
        String isbn,
        String author,
        String publisher,
        String thumbnailUrl,
        LocalDateTime createdAt
) {
    public static ShelfBookResponseDTO from(ShelfBook shelfBook) {
        Book book = shelfBook.getBook();
        return new ShelfBookResponseDTO(
                shelfBook.getId(),
                shelfBook.getBookTitle(),
                book != null ? book.getIsbn() : null,
                book != null ? book.getAuthor() : null,
                book != null ? book.getPublisher() : null,
                book != null ? book.getThumbnailUrl() : null,
                shelfBook.getCreatedAt()
        );
    }
}
