package com.dadok.community;

import java.time.LocalDateTime;

// 서버 → 프론트 : 댓글 하나
public record CommentResponseDTO(
        Long id,
        Long writerId,
        String writerNickname,
        String content,
        LocalDateTime createdAt,
        boolean deletable   // 내가 지울 수 있는지 (내가 쓴 댓글이거나, 내 노트에 달린 댓글)
) {
    public static CommentResponseDTO from(NoteComment c, Long viewerId) {
        boolean deletable = viewerId != null
                && (c.getUser().getId().equals(viewerId) || c.getNote().getUser().getId().equals(viewerId));
        return new CommentResponseDTO(c.getId(), c.getUser().getId(), c.getUser().getNickname(),
                c.getContent(), c.getCreatedAt(), deletable);
    }
}
