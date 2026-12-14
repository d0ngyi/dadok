package com.dadok.dto;

// 비밀번호 찾기 / 이메일 인증 요청 모양들
public final class PasswordResetDTOs {
    private PasswordResetDTOs() {}

    // POST /api/auth/password-reset/request
    public record ResetRequest(String email) {}

    // POST /api/auth/password-reset/confirm
    public record ResetConfirm(String token, String newPassword) {}

    // POST /api/auth/verify-email
    public record VerifyEmail(String token) {}
}
