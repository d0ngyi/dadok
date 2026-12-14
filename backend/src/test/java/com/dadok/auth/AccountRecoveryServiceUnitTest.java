package com.dadok.auth;

import com.dadok.entity.User;
import com.dadok.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

// 비밀번호 찾기 · 이메일 인증 단위 테스트
@ExtendWith(MockitoExtension.class)
class AccountRecoveryServiceUnitTest {

    @Mock UserRepository userRepository;
    @Mock AuthTokenRepository tokenRepository;
    @Mock AccountMailer mailer;

    final PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
    final LoginAttemptLimiter limiter = new LoginAttemptLimiter();
    AccountRecoveryService service;
    User user;

    @BeforeEach
    void setUp() {
        service = new AccountRecoveryService(userRepository, tokenRepository, mailer, encoder, limiter);
        user = User.ofEmail("a@b.com", encoder.encode("oldpass123"), "동이");
        ReflectionTestUtils.setField(user, "id", 1L);
    }

    @Test
    void 재설정_메일의_토큰은_DB에_해시로만_저장된다() {
        given(userRepository.findByEmail("a@b.com")).willReturn(Optional.of(user));

        service.requestPasswordReset(" A@B.com ");

        ArgumentCaptor<String> sentToken = ArgumentCaptor.forClass(String.class);
        verify(mailer).sendPasswordReset(eq("a@b.com"), eq("동이"), sentToken.capture());
        ArgumentCaptor<AuthToken> saved = ArgumentCaptor.forClass(AuthToken.class);
        verify(tokenRepository).save(saved.capture());
        assertThat(saved.getValue().getTokenHash()).isEqualTo(AccountRecoveryService.hash(sentToken.getValue()));
        assertThat(saved.getValue().getTokenHash()).isNotEqualTo(sentToken.getValue());
    }

    @Test
    void 없는_이메일이나_카카오_계정이면_메일을_보내지_않는다() {
        given(userRepository.findByEmail("none@b.com")).willReturn(Optional.empty());
        service.requestPasswordReset("none@b.com"); // 에러 없이 끝난다 (가입 여부를 알려 주지 않는다)
        verify(mailer, never()).sendPasswordReset(anyString(), anyString(), anyString());
    }

    @Test
    void 일분_안에_다시_요청하면_메일을_한_번만_보낸다() {
        given(userRepository.findByEmail("a@b.com")).willReturn(Optional.of(user));
        service.requestPasswordReset("a@b.com");
        service.requestPasswordReset("a@b.com");
        verify(mailer, times(1)).sendPasswordReset(anyString(), anyString(), anyString());
    }

    @Test
    void 올바른_토큰이면_비밀번호가_바뀌고_이메일도_인증된다() {
        AuthToken token = new AuthToken(user, AuthToken.Type.RESET_PASSWORD, AccountRecoveryService.hash("tok"),
                LocalDateTime.now().plusMinutes(30));
        given(tokenRepository.findByTokenHashAndType(AccountRecoveryService.hash("tok"), AuthToken.Type.RESET_PASSWORD))
                .willReturn(Optional.of(token));

        service.resetPassword("tok", "newpass456");

        assertThat(encoder.matches("newpass456", user.getPassword())).isTrue();
        assertThat(user.isEmailVerified()).isTrue();
        assertThat(token.getUsedAt()).isNotNull(); // 한 번 쓰면 끝
    }

    @Test
    void 만료되거나_이미_쓴_토큰은_거절한다() {
        AuthToken expired = new AuthToken(user, AuthToken.Type.RESET_PASSWORD, AccountRecoveryService.hash("old"),
                LocalDateTime.now().minusMinutes(1));
        given(tokenRepository.findByTokenHashAndType(AccountRecoveryService.hash("old"), AuthToken.Type.RESET_PASSWORD))
                .willReturn(Optional.of(expired));
        assertThatThrownBy(() -> service.resetPassword("old", "newpass456")).isInstanceOf(IllegalArgumentException.class);

        AuthToken used = new AuthToken(user, AuthToken.Type.RESET_PASSWORD, AccountRecoveryService.hash("used"),
                LocalDateTime.now().plusMinutes(30));
        used.use();
        given(tokenRepository.findByTokenHashAndType(AccountRecoveryService.hash("used"), AuthToken.Type.RESET_PASSWORD))
                .willReturn(Optional.of(used));
        assertThatThrownBy(() -> service.resetPassword("used", "newpass456")).isInstanceOf(IllegalArgumentException.class);
        assertThat(encoder.matches("oldpass123", user.getPassword())).isTrue();
    }

    @Test
    void 새_비밀번호가_규칙에_안_맞으면_토큰을_쓰지_않는다() {
        assertThatThrownBy(() -> service.resetPassword("tok", "short")).isInstanceOf(IllegalArgumentException.class);
        verify(tokenRepository, never()).findByTokenHashAndType(any(), any());
    }

    @Test
    void 이메일_인증_링크를_누르면_인증된다() {
        AuthToken token = new AuthToken(user, AuthToken.Type.VERIFY_EMAIL, AccountRecoveryService.hash("v"),
                LocalDateTime.now().plusHours(24));
        given(tokenRepository.findByTokenHashAndType(AccountRecoveryService.hash("v"), AuthToken.Type.VERIFY_EMAIL))
                .willReturn(Optional.of(token));

        service.verifyEmail("v");

        assertThat(user.isEmailVerified()).isTrue();
    }
}
