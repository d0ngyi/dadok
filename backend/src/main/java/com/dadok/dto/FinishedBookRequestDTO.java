package com.dadok.dto;

import java.time.LocalDate;

// 프론트 → 서버 : 완독 처리 요청
public record FinishedBookRequestDTO(
        String isbn,
        String bookTitle,
        LocalDate finishedDate
) {
}
