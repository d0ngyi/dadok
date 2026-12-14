package com.dadok.community;

import com.dadok.community.NotificationResponseDTO.Item;
import com.dadok.community.NotificationResponseDTO.Type;
import com.dadok.entity.User;
import com.dadok.repository.NoteLikeRepository;
import com.dadok.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// 알림: 내 노트에 달린 공감·댓글, 나를 팔로우한 사람을 최신순으로 모아서 보여준다.
// 알림 표를 따로 두지 않고 원래 기록에서 바로 만든다 (지우면 알림도 자연히 사라진다)
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class NotificationService {

    static final int LIMIT = 30;

    private final UserRepository userRepository;
    private final NoteLikeRepository noteLikeRepository;
    private final NoteCommentRepository commentRepository;
    private final FollowRepository followRepository;

    public NotificationResponseDTO list(Long userId) {
        User me = find(userId);
        LocalDateTime readAt = me.getNotificationsReadAt();
        PageRequest top = PageRequest.of(0, LIMIT);
        List<Item> items = new ArrayList<>();

        noteLikeRepository.findOnMyNotes(userId, top).forEach(l -> items.add(new Item(
                Type.LIKE, l.getUser().getId(), l.getUser().getNickname(),
                l.getNote().getId(), excerpt(l.getNote().getContent()), null, l.getCreatedAt(), isNew(l.getCreatedAt(), readAt))));
        commentRepository.findOnMyNotes(userId, top).forEach(c -> items.add(new Item(
                Type.COMMENT, c.getUser().getId(), c.getUser().getNickname(),
                c.getNote().getId(), excerpt(c.getNote().getContent()), excerpt(c.getContent()), c.getCreatedAt(), isNew(c.getCreatedAt(), readAt))));
        followRepository.findByFolloweeIdOrderByCreatedAtDesc(userId, top).forEach(f -> items.add(new Item(
                Type.FOLLOW, f.getFollower().getId(), f.getFollower().getNickname(),
                null, null, null, f.getCreatedAt(), isNew(f.getCreatedAt(), readAt))));

        List<Item> latest = items.stream()
                .sorted(Comparator.comparing(Item::createdAt).reversed())
                .limit(LIMIT)
                .toList();
        int unread = (int) latest.stream().filter(Item::unread).count();
        return new NotificationResponseDTO(unread, latest);
    }

    // 알림을 열어 봤다 → 지금까지의 알림은 모두 읽음
    @Transactional
    public void markRead(Long userId) {
        find(userId).markNotificationsRead();
    }

    private static boolean isNew(LocalDateTime at, LocalDateTime readAt) {
        return readAt == null || at.isAfter(readAt);
    }

    private static String excerpt(String text) {
        if (text == null) return null;
        String oneLine = text.replaceAll("\\s+", " ").trim();
        return oneLine.length() > 40 ? oneLine.substring(0, 40) + "…" : oneLine;
    }

    private User find(Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
}
