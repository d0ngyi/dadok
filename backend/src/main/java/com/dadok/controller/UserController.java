package com.dadok.controller;

import com.dadok.dto.NicknameCheckResponseDTO;
import com.dadok.dto.NicknameRequestDTO;
import com.dadok.dto.UserResponseDTO;
import com.dadok.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // 지금 로그인한 사람이 누구인지 알려주는 API
    @GetMapping("/me")
    public UserResponseDTO me(@AuthenticationPrincipal OAuth2User principal) {
        return UserResponseDTO.from(userService.findUser(userId(principal)));
    }

    // PATCH /api/users/me/nickname : { nickname } 닉네임 직접 정하기
    @PatchMapping("/me/nickname")
    public UserResponseDTO changeNickname(@AuthenticationPrincipal OAuth2User principal,
                                          @RequestBody NicknameRequestDTO requestDTO) {
        return UserResponseDTO.from(userService.changeNickname(userId(principal), requestDTO.nickname()));
    }

    // GET /api/users/nickname/check?nickname= : 쓸 수 있는 닉네임인지 (입력하는 동안 미리 확인)
    @GetMapping("/nickname/check")
    public NicknameCheckResponseDTO checkNickname(@AuthenticationPrincipal OAuth2User principal,
                                                  @RequestParam String nickname) {
        Long userId = principal != null ? userId(principal) : null;
        return userService.check(nickname, userId);
    }

    private Long userId(OAuth2User principal) {
        return ((Number) principal.getAttribute("userId")).longValue();
    }
}
