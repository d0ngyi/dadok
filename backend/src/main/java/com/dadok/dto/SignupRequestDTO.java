package com.dadok.dto;

// 프론트 → 서버 : 이메일 회원가입
// agreePrivacy: 개인정보 수집·이용 동의(필수), agreeAge: 만 14세 이상(필수)
public record SignupRequestDTO(String email, String password, String nickname, Boolean agreePrivacy, Boolean agreeAge) {
}
