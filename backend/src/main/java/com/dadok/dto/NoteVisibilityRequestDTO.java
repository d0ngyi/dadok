package com.dadok.dto;

// 프론트 → 서버 : 노트 공개 여부 바꾸기
public record NoteVisibilityRequestDTO(boolean publicNote) {
}
