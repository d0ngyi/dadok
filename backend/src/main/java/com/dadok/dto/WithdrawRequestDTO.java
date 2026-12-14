package com.dadok.dto;

// 프론트 → 서버 : 회원 탈퇴. 이메일 회원은 비밀번호로 한 번 더 확인 (카카오 회원은 비워도 됨)
public record WithdrawRequestDTO(String password) {
}
