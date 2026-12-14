package com.dadok.auth;

import com.dadok.entity.User;
import com.dadok.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 이메일 인증 + 비밀번호 찾기
 * - 링크의 토큰은 추측할 수 없는 무작위 32바이트, DB 에는 해시만 저장
 * - 같은 이메일로 1분 안에 다시 보내지 않는다 (메일 폭탄 방지)
 * - 비밀번호 찾기는 가입 여부와 상관없이 늘 같은 답을 준다 → 어떤 이메일이 가입돼 있는지 알아낼 수 없게
 */
@Service
@RequiredArgsConstructor
public class AccountRecoveryService {

    static final Duration VERIFY_VALID = Duration.ofHours(24);
    static final Duration RESET_VALID = Duration.ofMinutes(30);
    static final Duration RESEND_COOLDOWN = Duration.ofMinutes(1);

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final AuthTokenRepository tokenRepository;
    private final AccountMailer mailer;
    private final PasswordEncoder passwordEncoder;
    private final LoginAttemptLimiter loginLimiter;
    private final Map<String, Instant> lastSent = new ConcurrentHashMap<>(); // "종류:이메일" → 마지막으로 보낸 때
    private final Clock clock = Clock.systemUTC();

    // ===== 이메일 인증 =====

    // 가입 직후, 또는 "인증 메일 다시 보내기"
    @Transactional
    public void sendVerification(User user) {
        if (user.getEmail() == null || user.isEmailVerified()) return;
        if (!cooldownPassed("verify:" + user.getEmail())) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "인증 메일은 1분에 한 번만 보낼 수 있어요.");
        }
        String token = issue(user, AuthToken.Type.VERIFY_EMAIL, VERIFY_VALID);
        mailer.sendVerification(user.getEmail(), user.getNickname(), token);
    }

    @Transactional
    public void resendVerification(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if (user.getEmail() == null) throw new IllegalArgumentException("카카오로 가입한 계정은 이메일 인증이 필요 없어요.");
        if (user.isEmailVerified()) throw new IllegalArgumentException("이미 인증된 이메일이에요.");
        sendVerification(user);
    }

    @Transactional
    public User verifyEmail(String token) {
        AuthToken found = use(token, AuthToken.Type.VERIFY_EMAIL, "인증 링크가 만료됐거나 이미 사용됐어요. 설정에서 인증 메일을 다시 받아 주세요.");
        found.getUser().verifyEmail();
        return found.getUser();
    }

    // ===== 비밀번호 찾기 =====

    // 가입된 이메일이 아니거나 카카오 계정이면 조용히 아무것도 하지 않는다 (응답은 늘 같다)
    @Transactional
    public void requestPasswordReset(String rawEmail) {
        String email = rawEmail == null ? "" : rawEmail.trim().toLowerCase(Locale.ROOT);
        if (email.isEmpty()) throw new IllegalArgumentException("이메일을 적어 주세요.");
        if (!cooldownPassed("reset:" + email)) return; // 1분 안에 또 누르면 메일을 더 보내지 않는다
        userRepository.findByEmail(email)
                .filter(u -> u.getPassword() != null)
                .ifPresent(user -> {
                    String token = issue(user, AuthToken.Type.RESET_PASSWORD, RESET_VALID);
                    mailer.sendPasswordReset(email, user.getNickname(), token);
                });
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        AuthService.validatePassword(newPassword);
        AuthToken found = use(token, AuthToken.Type.RESET_PASSWORD, "재설정 링크가 만료됐거나 이미 사용됐어요. 비밀번호 찾기를 다시 해 주세요.");
        User user = found.getUser();
        user.changePassword(passwordEncoder.encode(newPassword));
        user.verifyEmail(); // 메일의 링크를 눌렀으니 이메일 주인이 맞다
        loginLimiter.succeed(user.getEmail()); // 잠겨 있었다면 풀어 준다
    }

    // ===== 공통 =====

    private String issue(User user, AuthToken.Type type, Duration valid) {
        LocalDateTime now = LocalDateTime.now();
        tokenRepository.expireAll(user.getId(), type, now); // 예전 링크는 못 쓰게
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        tokenRepository.save(new AuthToken(user, type, hash(token), now.plus(valid)));
        return token;
    }

    private AuthToken use(String token, AuthToken.Type type, String expiredMessage) {
        if (token == null || token.isBlank()) throw new IllegalArgumentException(expiredMessage);
        AuthToken found = tokenRepository.findByTokenHashAndType(hash(token.trim()), type)
                .filter(t -> t.usable(LocalDateTime.now()))
                .orElseThrow(() -> new IllegalArgumentException(expiredMessage));
        found.use();
        return found;
    }

    private boolean cooldownPassed(String key) {
        Instant now = clock.instant();
        Instant before = lastSent.get(key);
        if (before != null && Duration.between(before, now).compareTo(RESEND_COOLDOWN) < 0) return false;
        lastSent.put(key, now);
        return true;
    }

    static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
