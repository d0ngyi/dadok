package com.dadok.dto;

// 프론트 → 서버 : 이메일 로그인
public record LoginRequestDTO(String email, String password) {
}
