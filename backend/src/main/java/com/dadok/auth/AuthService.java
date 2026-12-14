package com.dadok.auth;

import com.dadok.dto.NicknameCheckResponseDTO;
import com.dadok.dto.SignupRequestDTO;
import com.dadok.entity.User;
import com.dadok.repository.UserRepository;
import com.dadok.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.regex.Pattern;

// 이메일 회원가입 / 로그인 (카카오 로그인은 security/CustomOAuth2UserService 가 맡는다)
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AuthService {

    private static final Pattern EMAIL_RULE = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$");
    // 8~64자, 영문과 숫자가 하나 이상씩
    private static final Pattern PASSWORD_RULE = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{8,64}$");
    // 아이디가 없을 때와 비밀번호가 틀릴 때 같은 문장을 쓴다 → 어떤 이메일이 가입돼 있는지 알아낼 수 없게
    static final String LOGIN_FAILED = "이메일 또는 비밀번호가 맞지 않아요.";

    private final UserRepository userRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final LoginAttemptLimiter limiter;

    @Transactional
    public User signup(SignupRequestDTO dto) {
        String email = normalize(dto.email());
        if (!EMAIL_RULE.matcher(email).matches() || email.length() > 100) {
            throw new IllegalArgumentException("이메일 형식이 올바르지 않아요.");
        }
        validatePassword(dto.password());
        if (!Boolean.TRUE.equals(dto.agreePrivacy()) || !Boolean.TRUE.equals(dto.agreeAge())) {
            throw new IllegalArgumentException("필수 항목(개인정보 수집·이용 동의, 만 14세 이상)에 동의해 주세요.");
        }
        NicknameCheckResponseDTO nickname = userService.check(dto.nickname(), null); // 카카오 가입과 같은 닉네임 규칙
        if (!nickname.available()) {
            throw new IllegalArgumentException(nickname.message());
        }
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 가입된 이메일이에요. 로그인해 주세요.");
        }
        return userRepository.save(User.ofEmail(email, passwordEncoder.encode(dto.password()), dto.nickname().trim()));
    }

    public User login(String rawEmail, String password) {
        String email = normalize(rawEmail);
        long locked = limiter.lockedMinutes(email);
        if (locked > 0) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "비밀번호를 여러 번 틀려서 잠시 막아 뒀어요. " + locked + "분 뒤에 다시 시도해 주세요.");
        }
        User user = userRepository.findByEmail(email)
                .filter(u -> u.getPassword() != null && password != null && passwordEncoder.matches(password, u.getPassword()))
                .orElse(null);
        if (user == null) {
            limiter.fail(email);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, LOGIN_FAILED);
        }
        limiter.succeed(email);
        return user;
    }

    // 비밀번호 규칙 검사 (가입, 비밀번호 변경에서 같이 쓴다)
    static void validatePassword(String password) {
        if (password == null || !PASSWORD_RULE.matcher(password).matches()) {
            throw new IllegalArgumentException("비밀번호는 영문과 숫자를 섞어 8자 이상으로 정해 주세요.");
        }
    }

    // 대소문자, 앞뒤 공백 차이로 다른 계정이 생기지 않게
    private String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
