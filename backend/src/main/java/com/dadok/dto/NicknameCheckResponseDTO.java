package com.dadok.dto;

// 서버 → 프론트 : 닉네임을 쓸 수 있는지 (message 는 못 쓰는 이유)
public record NicknameCheckResponseDTO(boolean available, String message) {
}
