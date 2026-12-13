package com.dadok.dto;

import com.dadok.entity.FinishedBook;

import java.time.LocalDate;

// 서버 → 프론트 : 완독한 책 하나
public record FinishedBookResponseDTO(
        Long id,
        String isbn,
        String bookTitle,
        LocalDate finishedDate
) {
    public static FinishedBookResponseDTO from(FinishedBook finishedBook) {
        return new FinishedBookResponseDTO(
                finishedBook.getId(),
                finishedBook.getIsbn(),
                finishedBook.getBookTitle(),
                finishedBook.getFinishedDate()
        );
    }
}
