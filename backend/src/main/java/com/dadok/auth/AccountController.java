package com.dadok.auth;

import com.dadok.dto.PasswordChangeRequestDTO;
import com.dadok.dto.WithdrawRequestDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.bind.annotation.*;

// 내 계정 (로그인 필요: /api/users/me/** 규칙)
@RestController
@RequestMapping("/api/users/me")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final AccountRecoveryService recoveryService;

    // POST /api/users/me/verify-email/resend : 인증 메일 다시 보내기 (1분에 한 번) → 204
    @PostMapping("/verify-email/resend")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resendVerification(@AuthenticationPrincipal OAuth2User principal) {
        recoveryService.resendVerification(userId(principal));
    }

    // PATCH /api/users/me/password : { currentPassword, newPassword } (이메일 회원만)
    @PatchMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal OAuth2User principal, @RequestBody PasswordChangeRequestDTO dto) {
        accountService.changePassword(userId(principal), dto.currentPassword(), dto.newPassword());
    }

    // DELETE /api/users/me : { password } 회원 탈퇴 → 데이터 삭제 후 로그아웃
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void withdraw(@AuthenticationPrincipal OAuth2User principal, @RequestBody(required = false) WithdrawRequestDTO dto,
                         HttpServletRequest request, HttpServletResponse response) {
        accountService.withdraw(userId(principal), dto != null ? dto.password() : null);
        // 세션을 지워서 바로 로그아웃
        new SecurityContextLogoutHandler().logout(request, response, SecurityContextHolder.getContext().getAuthentication());
    }

    private Long userId(OAuth2User principal) {
        return ((Number) principal.getAttribute("userId")).longValue();
    }
}
