package com.dadok.dto;

import com.dadok.entity.ShelfBook;

import java.time.LocalDate;

// 서버 → 프론트 : 완독한 책 하나 (id 는 내 책(ShelfBook) 번호)
public record FinishedBookResponseDTO(
        Long id,
        String isbn,
        String bookTitle,
        LocalDate finishedDate
) {
    public static FinishedBookResponseDTO from(ShelfBook shelf) {
        return new FinishedBookResponseDTO(shelf.getId(), shelf.getIsbn(), shelf.getBookTitle(), shelf.getFinishedDate());
    }
}
