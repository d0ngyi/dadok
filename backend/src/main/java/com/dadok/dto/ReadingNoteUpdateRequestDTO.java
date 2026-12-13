package com.dadok.dto;

import java.time.LocalDate;

// 프론트 → 서버 : 독서노트 수정
public record ReadingNoteUpdateRequestDTO(
        LocalDate readDate,
        Integer page,
        String content
) {
}
