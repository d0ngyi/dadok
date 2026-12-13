package com.dadok.dto;

import com.dadok.entity.Review;

import java.time.LocalDateTime;

public record ReviewResponseDTO(
        Long id,
        String isbn,
        String bookTitle,
        Long writerId,
        String writerNickname,
        String oneLineReview,
        double rating,
        String content,
        boolean spoiler,
        LocalDateTime createdAt
) {
    public static ReviewResponseDTO from(Review review) {
        return new ReviewResponseDTO(
                review.getId(),
                review.getBook().getIsbn(),
                review.getBook().getTitle(),
                review.getUser().getId(),
                review.getUser().getNickname(),
                review.getOneLineReview(),
                review.getRating() / 2.0,
                review.getContent(),
                review.isSpoiler(),
                review.getCreatedAt()
        );
    }
}
