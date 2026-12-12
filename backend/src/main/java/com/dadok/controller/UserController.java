package com.dadok.controller;

import com.dadok.dto.UserResponseDTO;
import com.dadok.entity.User;
import com.dadok.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;

    // 지금 로그인한 사람이 누구인지 알려주는 API
    @GetMapping("/me")
    public UserResponseDTO me(@AuthenticationPrincipal OAuth2User principal) {
        Long userId = ((Number) principal.getAttribute("userId")).longValue();
        User user = userRepository.findById(userId).orElseThrow();
        return UserResponseDTO.from(user);
    }
}
