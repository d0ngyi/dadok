package com.dadok.service;

import com.dadok.dto.NicknameCheckResponseDTO;
import com.dadok.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

// DB 없이 Mockito 로 가짜 Repository 를 넣어서 서비스 로직만 빠르게 테스트한다
@ExtendWith(MockitoExtension.class)
class UserServiceUnitTest {

    @Mock
    UserRepository userRepository;

    @InjectMocks
    UserService userService;

    @Test
    void 규칙에_맞고_중복이_아니면_사용_가능() {
        given(userRepository.existsByNicknameAndIdNot("새벽독서가", 1L)).willReturn(false);

        NicknameCheckResponseDTO result = userService.check("새벽독서가", 1L);

        assertThat(result.available()).isTrue();
    }

    @Test
    void 너무_짧거나_특수문자가_있으면_사용_불가() {
        assertThat(userService.check("a", 1L).available()).isFalse();
        assertThat(userService.check("책!좋아", 1L).available()).isFalse();
        assertThat(userService.check("열세글자가넘는아주긴닉네임", 1L).available()).isFalse();
    }

    @Test
    void 다른_사람이_쓰는_닉네임이면_사용_불가() {
        given(userRepository.existsByNicknameAndIdNot("책먹는하마", 1L)).willReturn(true);

        assertThat(userService.check("책먹는하마", 1L).available()).isFalse();
    }
}
