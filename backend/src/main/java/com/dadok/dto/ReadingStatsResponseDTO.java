package com.dadok.dto;

import java.util.List;

// 서버 → 프론트 : 한 해의 독서 통계
public record ReadingStatsResponseDTO(
        int year,
        Integer goal,                    // 목표 권수 (안 정했으면 null)
        int finishedCount,               // 올해 완독한 책 수
        int noteCount,                   // 올해 쓴 기록 수
        List<Integer> monthlyFinished,   // 1~12월 완독 수 (12칸)
        List<Integer> monthlyNotes,      // 1~12월 기록 수 (12칸)
        int currentStreak,               // 지금 이어지고 있는 연속 기록 일수
        int longestStreak,               // 지금까지 가장 길었던 연속 기록 일수
        boolean recordedToday            // 오늘 기록했는지
) {
}
