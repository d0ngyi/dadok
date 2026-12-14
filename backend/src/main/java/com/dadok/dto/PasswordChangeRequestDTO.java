package com.dadok.dto;

// 프론트 → 서버 : 비밀번호 바꾸기
public record PasswordChangeRequestDTO(String currentPassword, String newPassword) {
}
