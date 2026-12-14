package com.dadok.community;

// 둘러보기 옆 "함께 읽는 독자": 최근 공개 기록이 많은 독자 (아직 팔로우하지 않은 사람)
public record ReaderSuggestionDTO(
        Long id,
        String nickname,
        int recentNoteCount,   // 최근 공개 기록 수
        String lastBookTitle   // 가장 최근에 기록한 책
) {
}
