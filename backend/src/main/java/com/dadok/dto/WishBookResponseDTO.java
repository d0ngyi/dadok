package com.dadok.dto;

import com.dadok.entity.ShelfBook;

import java.time.LocalDateTime;

// 서버 → 프론트 : 읽고 싶은 책 하나 (책 정보 포함, id 는 내 책(ShelfBook) 번호)
public record WishBookResponseDTO(
        Long id,
        BookResponseDTO book,
        String status,
        LocalDateTime createdAt
) {
    public static WishBookResponseDTO from(ShelfBook shelf) {
        return new WishBookResponseDTO(shelf.getId(), BookResponseDTO.from(shelf.getBook()), shelf.getStatus().name(), shelf.getCreatedAt());
    }
}
