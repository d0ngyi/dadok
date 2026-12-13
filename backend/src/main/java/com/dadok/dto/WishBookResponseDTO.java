package com.dadok.dto;

import com.dadok.entity.WishBook;

import java.time.LocalDateTime;

// 서버 → 프론트 : 읽고 싶은 책 하나 (책 정보 포함)
public record WishBookResponseDTO(
        Long id,
        BookResponseDTO book,
        LocalDateTime createdAt
) {
    public static WishBookResponseDTO from(WishBook wishBook) {
        return new WishBookResponseDTO(
                wishBook.getId(),
                BookResponseDTO.from(wishBook.getBook()),
                wishBook.getCreatedAt()
        );
    }
}
