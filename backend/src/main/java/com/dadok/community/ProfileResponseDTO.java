package com.dadok.community;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

// 서버 → 프론트 : 독자 프로필
public record ProfileResponseDTO(
        Long id,
        String nickname,
        LocalDateTime joinedAt,
        boolean me,               // 내 프로필인지
        boolean followedByMe,     // 내가 팔로우하는지
        long followerCount,
        long followingCount,
        long publicNoteCount,
        int finishedCount,        // 지금까지 완독한 책
        List<ShelfItem> reading,  // 읽는 중
        List<ShelfItem> finished, // 최근 완독
        Map<LocalDate, Integer> activity // 최근 26주 날짜별 기록 수 (독서 잔디). 다른 사람에게는 공개 기록만 센다
) {
    public record ShelfItem(String title, String isbn, String author, String thumbnailUrl, LocalDate finishedDate) {
    }
}
