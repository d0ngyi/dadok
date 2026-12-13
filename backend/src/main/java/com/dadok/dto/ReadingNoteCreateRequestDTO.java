package com.dadok.dto;

import java.time.LocalDate;

// 프론트 → 서버 : 독서노트 작성 요청
// book : 카카오 검색에서 고른 책 (직접 입력했으면 null 이고 bookTitle 만 온다)
public record ReadingNoteCreateRequestDTO(
        BookCreateRequestDTO book,
        String bookTitle,
        LocalDate readDate,
        Integer page,
        boolean finished,   // "완독" 을 눌렀으면 true
        boolean publicNote, // "공개" 를 눌렀으면 true
        String content
) {
}
