package com.dadok.auth;

import com.dadok.dto.LoginRequestDTO;
import com.dadok.dto.PasswordResetDTOs.ResetConfirm;
import com.dadok.dto.PasswordResetDTOs.ResetRequest;
import com.dadok.dto.PasswordResetDTOs.VerifyEmail;
import com.dadok.dto.SignupRequestDTO;
import com.dadok.dto.UserResponseDTO;
import com.dadok.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// 이메일 회원가입 / 로그인. 로그아웃은 카카오와 같이 POST /api/auth/logout (SecurityConfig)
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final AccountRecoveryService recoveryService;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    // POST /api/auth/signup : { email, password, nickname } → 가입하고 바로 로그인
    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDTO signup(@RequestBody SignupRequestDTO dto, HttpServletRequest request, HttpServletResponse response) {
        User user = authService.signup(dto);
        recoveryService.sendVerification(user); // 인증 메일 (인증 전에도 바로 쓸 수 있다)
        startSession(user, request, response);
        return UserResponseDTO.from(user);
    }

    // POST /api/auth/password-reset/request : { email } → 늘 202 (가입 여부를 알려 주지 않는다)
    @PostMapping("/password-reset/request")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void requestPasswordReset(@RequestBody ResetRequest dto) {
        recoveryService.requestPasswordReset(dto.email());
    }

    // POST /api/auth/password-reset/confirm : { token, newPassword } → 204
    @PostMapping("/password-reset/confirm")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmPasswordReset(@RequestBody ResetConfirm dto) {
        recoveryService.resetPassword(dto.token(), dto.newPassword());
    }

    // POST /api/auth/verify-email : { token } → 인증된 회원 정보
    @PostMapping("/verify-email")
    public UserResponseDTO verifyEmail(@RequestBody VerifyEmail dto) {
        return UserResponseDTO.from(recoveryService.verifyEmail(dto.token()));
    }

    // POST /api/auth/login : { email, password }
    @PostMapping("/login")
    public UserResponseDTO login(@RequestBody LoginRequestDTO dto, HttpServletRequest request, HttpServletResponse response) {
        User user = authService.login(dto.email(), dto.password());
        startSession(user, request, response);
        return UserResponseDTO.from(user);
    }

    /**
     * 로그인 상태를 세션에 저장한다. (카카오 로그인 뒤와 똑같은 JSESSIONID 쿠키 방식)
     * 다른 컨트롤러들은 @AuthenticationPrincipal OAuth2User 에서 "userId" 를 꺼내 쓰므로,
     * 이메일 로그인도 같은 모양(OAuth2User + userId)으로 넣어 준다 → 다른 코드는 하나도 안 바꿔도 된다.
     */
    private void startSession(User user, HttpServletRequest request, HttpServletResponse response) {
        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));
        DefaultOAuth2User principal = new DefaultOAuth2User(
                authorities, Map.of("userId", user.getId(), "loginType", "email"), "userId");
        var authentication = UsernamePasswordAuthenticationToken.authenticated(principal, null, authorities);

        // 세션 고정 공격 방지: 로그인 전 세션 번호를 그대로 쓰지 않고 새 번호로 바꾼다
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }
}
