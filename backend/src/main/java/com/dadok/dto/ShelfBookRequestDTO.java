package com.dadok.dto;

// 프론트 → 서버 : 책장에 책 추가
// book : 검색에서 고른 책 (직접 적었으면 null 이고 bookTitle 만)
public record ShelfBookRequestDTO(BookCreateRequestDTO book, String bookTitle) {
}
