package com.dadok.dto;

import java.util.List;

// 서버 → 프론트 : 둘러보기 화면의 하이라이트
public record FeedHighlightsResponseDTO(
        PublicNoteResponseDTO todayNote,          // 오늘의 기록 (없으면 null)
        List<TrendingBook> trendingBooks,         // 요즘 많이 기록되는 책 TOP 5
        List<PublicNoteResponseDTO> recentFinishers // 이번 주 완독 기록
) {
    public record TrendingBook(
            String isbn,
            String title,
            String author,
            String thumbnailUrl,
            int noteCount,     // 최근 공개 기록 수
            int readerCount    // 기록한 독자 수
    ) {
    }
}
