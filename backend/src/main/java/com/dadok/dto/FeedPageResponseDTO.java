package com.dadok.dto;

import java.util.List;

// 서버 → 프론트 : 피드 한 페이지 (hasNext 가 true 면 다음 페이지를 더 불러올 수 있다)
public record FeedPageResponseDTO(
        List<PublicNoteResponseDTO> items,
        int page,
        boolean hasNext
) {
}
