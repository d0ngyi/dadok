package com.dadok.controller;

import com.dadok.dto.BookReviewsResponseDTO;
import com.dadok.dto.ReviewCreateRequestDTO;
import com.dadok.dto.ReviewResponseDTO;
import com.dadok.dto.ReviewUpdateRequestDTO;
import com.dadok.entity.Review;
import com.dadok.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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

    // GET /api/reviews?isbn=... : 한 책의 리뷰 목록 + 평균 별점 (로그인 없이 누구나)
    @GetMapping
    public BookReviewsResponseDTO getBookReviews(@RequestParam String isbn) {
        return reviewService.getBookReviews(isbn);
    }

    // GET /api/reviews/recent : 최근 리뷰 (로그인 없이 누구나)
    @GetMapping("/recent")
    public List<ReviewResponseDTO> getRecentReviews() {
        return reviewService.getRecentReviews();
    }

    // PUT /api/reviews/{id} : 내 리뷰 수정
    @PutMapping("/{id}")
    public ReviewResponseDTO updateReview(@AuthenticationPrincipal OAuth2User principal,
                                          @PathVariable Long id,
                                          @RequestBody ReviewUpdateRequestDTO requestDTO) {
        Long userId = ((Number) principal.getAttribute("userId")).longValue();
        return ReviewResponseDTO.from(reviewService.updateReview(userId, id, requestDTO));
    }

    // DELETE /api/reviews/{id} : 내 리뷰 삭제
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(@AuthenticationPrincipal OAuth2User principal, @PathVariable Long id) {
        Long userId = ((Number) principal.getAttribute("userId")).longValue();
        reviewService.deleteReview(userId, id);
    }
}
