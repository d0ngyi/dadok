package com.dadok.community;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

// 커뮤니티 API: 댓글, 프로필, 팔로우, 알림
// 보기(GET)는 누구나, 쓰기는 로그인 필요 (로그인 안 했으면 401)
@RestController
@RequiredArgsConstructor
public class CommunityController {

    private final CommentService commentService;
    private final ProfileService profileService;
    private final NotificationService notificationService;

    // ===== 댓글 =====

    // GET /api/feed/{noteId}/comments
    @GetMapping("/api/feed/{noteId}/comments")
    public List<CommentResponseDTO> comments(@AuthenticationPrincipal OAuth2User principal, @PathVariable Long noteId) {
        return commentService.list(noteId, userIdOrNull(principal));
    }

    // POST /api/feed/{noteId}/comments { content } → 201
    @PostMapping("/api/feed/{noteId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponseDTO addComment(@AuthenticationPrincipal OAuth2User principal, @PathVariable Long noteId,
                                         @RequestBody CommentRequestDTO dto) {
        return commentService.add(requireUserId(principal), noteId, dto.content());
    }

    // DELETE /api/feed/comments/{commentId} → 204
    @DeleteMapping("/api/feed/comments/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(@AuthenticationPrincipal OAuth2User principal, @PathVariable Long commentId) {
        commentService.delete(requireUserId(principal), commentId);
    }

    // ===== 프로필 · 팔로우 =====

    // GET /api/users/{id}/profile
    @GetMapping("/api/users/{id}/profile")
    public ProfileResponseDTO profile(@AuthenticationPrincipal OAuth2User principal, @PathVariable Long id) {
        return profileService.getProfile(id, userIdOrNull(principal));
    }

    // GET /api/users/suggested?limit=5 → 함께 읽는 독자 추천 (누구나)
    @GetMapping("/api/users/suggested")
    public List<ReaderSuggestionDTO> suggested(@AuthenticationPrincipal OAuth2User principal,
                                               @RequestParam(defaultValue = "5") int limit) {
        return profileService.suggestions(userIdOrNull(principal), limit);
    }

    // POST /api/users/{id}/follow → { followerCount }
    @PostMapping("/api/users/{id}/follow")
    public Map<String, Long> follow(@AuthenticationPrincipal OAuth2User principal, @PathVariable Long id) {
        return Map.of("followerCount", profileService.follow(requireUserId(principal), id));
    }

    // DELETE /api/users/{id}/follow → { followerCount }
    @DeleteMapping("/api/users/{id}/follow")
    public Map<String, Long> unfollow(@AuthenticationPrincipal OAuth2User principal, @PathVariable Long id) {
        return Map.of("followerCount", profileService.unfollow(requireUserId(principal), id));
    }

    // ===== 알림 (/api/users/me/** 는 SecurityConfig 에서 로그인 필요) =====

    // GET /api/users/me/notifications
    @GetMapping("/api/users/me/notifications")
    public NotificationResponseDTO notifications(@AuthenticationPrincipal OAuth2User principal) {
        return notificationService.list(requireUserId(principal));
    }

    // POST /api/users/me/notifications/read → 204
    @PostMapping("/api/users/me/notifications/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markRead(@AuthenticationPrincipal OAuth2User principal) {
        notificationService.markRead(requireUserId(principal));
    }

    private Long userIdOrNull(OAuth2User principal) {
        return principal != null ? ((Number) principal.getAttribute("userId")).longValue() : null;
    }

    private Long requireUserId(OAuth2User principal) {
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return userIdOrNull(principal);
    }
}
