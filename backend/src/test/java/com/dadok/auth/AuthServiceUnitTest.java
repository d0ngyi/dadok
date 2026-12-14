package com.dadok.auth;

import com.dadok.dto.NicknameCheckResponseDTO;
import com.dadok.dto.SignupRequestDTO;
import com.dadok.entity.User;
import com.dadok.repository.UserRepository;
import com.dadok.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

// 이메일 회원가입·로그인 단위 테스트 (비밀번호 암호화는 진짜 BCrypt 를 쓴다)
@ExtendWith(MockitoExtension.class)
class AuthServiceUnitTest {

    @Mock UserRepository userRepository;
    @Mock UserService userService;

    final PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
    final LoginAttemptLimiter limiter = new LoginAttemptLimiter();
    AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, userService, encoder, limiter);
        lenient().when(userService.check(any(), any())).thenReturn(new NicknameCheckResponseDTO(true, "ok"));
    }

    @Test
    void 가입하면_비밀번호는_암호화해서_저장하고_이메일은_소문자로() {
        given(userRepository.save(any(User.class))).willAnswer(inv -> inv.getArgument(0));

        User user = authService.signup(new SignupRequestDTO("  Dongi@Example.com ", "booklover1", "동이", true, true));

        assertThat(user.getEmail()).isEqualTo("dongi@example.com");
        assertThat(user.getPassword()).isNotEqualTo("booklover1").startsWith("{bcrypt}");
        assertThat(encoder.matches("booklover1", user.getPassword())).isTrue();
        assertThat(user.isNicknameSet()).isTrue();
    }

    @Test
    void 약한_비밀번호는_가입할_수_없다() {
        assertThatThrownBy(() -> authService.signup(new SignupRequestDTO("a@b.com", "12345678", "동이", true, true)))
                .isInstanceOf(IllegalArgumentException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void 필수_동의를_안_하면_가입할_수_없다() {
        assertThatThrownBy(() -> authService.signup(new SignupRequestDTO("a@b.com", "booklover1", "동이", true, false)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> authService.signup(new SignupRequestDTO("a@b.com", "booklover1", "동이", null, true)))
                .isInstanceOf(IllegalArgumentException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void 이미_있는_이메일이면_409() {
        given(userRepository.existsByEmail("a@b.com")).willReturn(true);

        assertThatThrownBy(() -> authService.signup(new SignupRequestDTO("a@b.com", "booklover1", "동이", true, true)))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
    }

    @Test
    void 비밀번호가_맞으면_로그인되고_틀리면_401() {
        User user = User.ofEmail("a@b.com", encoder.encode("booklover1"), "동이");
        given(userRepository.findByEmail("a@b.com")).willReturn(Optional.of(user));

        assertThat(authService.login("A@B.com", "booklover1")).isSameAs(user);
        assertThatThrownBy(() -> authService.login("a@b.com", "wrong-pass1"))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED));
    }

    @Test
    void 다섯_번_틀리면_맞는_비밀번호도_잠시_막힌다() {
        User user = User.ofEmail("a@b.com", encoder.encode("booklover1"), "동이");
        given(userRepository.findByEmail("a@b.com")).willReturn(Optional.of(user));

        for (int i = 0; i < LoginAttemptLimiter.MAX_FAILURES; i++) {
            assertThatThrownBy(() -> authService.login("a@b.com", "wrong-pass1")).isInstanceOf(ResponseStatusException.class);
        }
        assertThatThrownBy(() -> authService.login("a@b.com", "booklover1"))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS));
    }
}
