package com.dadok.community;

import java.time.LocalDateTime;
import java.util.List;

// 서버 → 프론트 : 알림 목록. 따로 저장하지 않고 공감·댓글·팔로우 기록에서 바로 만든다
public record NotificationResponseDTO(int unreadCount, List<Item> items) {

    public enum Type { LIKE, COMMENT, FOLLOW }

    public record Item(
            Type type,
            Long actorId,
            String actorNickname,
            Long noteId,        // 공감·댓글: 어느 노트인지 (팔로우는 null)
            String noteExcerpt, // 노트 앞부분
            String comment,     // 댓글 내용 (댓글 알림만)
            LocalDateTime createdAt,
            boolean unread
    ) {
    }
}
