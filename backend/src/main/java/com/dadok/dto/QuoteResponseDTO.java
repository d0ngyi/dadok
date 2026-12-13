package com.dadok.dto;

import com.dadok.entity.Book;
import com.dadok.entity.Quote;

import java.time.LocalDateTime;

// 서버 → 프론트 : 모은 문장 하나 (책 정보 필드 이름은 독서노트·책장과 같게)
public record QuoteResponseDTO(
        Long id,
        String bookTitle,
        String isbn,
        String author,
        String thumbnailUrl,
        String content,
        Integer page,
        LocalDateTime createdAt
) {
    public static QuoteResponseDTO from(Quote quote) {
        Book book = quote.getBook();
        return new QuoteResponseDTO(
                quote.getId(),
                quote.getBookTitle(),
                book != null ? book.getIsbn() : null,
                book != null ? book.getAuthor() : null,
                book != null ? book.getThumbnailUrl() : null,
                quote.getContent(),
                quote.getPage(),
                quote.getCreatedAt()
        );
    }
}
