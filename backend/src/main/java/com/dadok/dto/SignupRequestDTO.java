package com.dadok.dto;

// 프론트 → 서버 : 이메일 회원가입
public record SignupRequestDTO(String email, String password, String nickname) {
}
