package com.dadok.dto;

import java.util.List;

// 서버 → 프론트 : 한 책의 리뷰 목록 + 평균 별점
public record BookReviewsResponseDTO(
        String isbn,
        double averageRating,   // 5점 만점 (리뷰 없으면 0)
        int reviewCount,
        List<ReviewResponseDTO> reviews
) {
}
