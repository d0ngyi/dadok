package com.dadok.controller;

import com.dadok.dto.FeedHighlightsResponseDTO;
import com.dadok.dto.FeedPageResponseDTO;
import com.dadok.dto.PublicNoteResponseDTO;
import com.dadok.service.FeedService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

// 둘러보기 피드 API
// 목록/하이라이트는 누구나, 공감은 로그인 필요 (로그인 안 했으면 직접 401)
@RestController
@RequestMapping("/api/feed")
@RequiredArgsConstructor
public class FeedController {

    private final FeedService feedService;

    // GET /api/feed?sort=latest|finished|popular|following&isbn=&writerId=&page=0&size=12
    @GetMapping
    public FeedPageResponseDTO getFeed(@AuthenticationPrincipal OAuth2User principal,
                                       @RequestParam(defaultValue = "latest") String sort,
                                       @RequestParam(required = false) String isbn,
                                       @RequestParam(required = false) Long writerId,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "12") int size) {
        return feedService.getPublicNotes(isbn, sort, writerId, userIdOrNull(principal), page, size);
    }

    // GET /api/feed/{noteId} → 공개 기록 하나 (공유 링크용)
    @GetMapping("/{noteId}")
    public PublicNoteResponseDTO getNote(@AuthenticationPrincipal OAuth2User principal, @PathVariable Long noteId) {
        return feedService.getPublicNote(noteId, userIdOrNull(principal));
    }

    // GET /api/feed/highlights
    @GetMapping("/highlights")
    public FeedHighlightsResponseDTO getHighlights(@AuthenticationPrincipal OAuth2User principal) {
        return feedService.getHighlights(userIdOrNull(principal));
    }

    // POST /api/feed/{noteId}/like → { likeCount }
    @PostMapping("/{noteId}/like")
    public Map<String, Long> like(@AuthenticationPrincipal OAuth2User principal, @PathVariable Long noteId) {
        return Map.of("likeCount", feedService.like(requireUserId(principal), noteId));
    }

    // DELETE /api/feed/{noteId}/like → { likeCount }
    @DeleteMapping("/{noteId}/like")
    public Map<String, Long> unlike(@AuthenticationPrincipal OAuth2User principal, @PathVariable Long noteId) {
        return Map.of("likeCount", feedService.unlike(requireUserId(principal), noteId));
    }

    private Long userIdOrNull(OAuth2User principal) {
        return principal != null ? ((Number) principal.getAttribute("userId")).longValue() : null;
    }

    private Long requireUserId(OAuth2User principal) {
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return userIdOrNull(principal);
    }
}
