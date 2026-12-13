package com.dadok.controller;

import com.dadok.dto.ReviewCreateRequestDTO;
import com.dadok.dto.ReviewResponseDTO;
import com.dadok.entity.Review;
import com.dadok.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public ReviewResponseDTO registerReview(@AuthenticationPrincipal OAuth2User principal,
                                            @RequestBody ReviewCreateRequestDTO requestDTO) {
        // 로그인할 때 CustomOAuth2UserService가 넣어 둔 우리 서비스의 회원 번호
        Long userId = ((Number) principal.getAttribute("userId")).longValue();

        Review review = reviewService.registerReview(userId, requestDTO);

        return ReviewResponseDTO.from(review);
    }
}
