package com.dadok.dto;

// 프론트 → 서버 : 리뷰 수정 (책은 그대로, 내용만)
public record ReviewUpdateRequestDTO(
        String oneLineReview,
        int rating,
        String content,
        boolean spoiler
) {
}
