package com.dadok.dto;

// 프론트 → 서버 : 문장 저장
// book : 검색에서 고른 책 (직접 적었으면 null 이고 bookTitle 만)
public record QuoteRequestDTO(BookCreateRequestDTO book, String bookTitle, String content, Integer page) {
}
