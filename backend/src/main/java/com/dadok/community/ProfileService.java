package com.dadok.community;

import com.dadok.community.ProfileResponseDTO.ShelfItem;
import com.dadok.entity.Book;
import com.dadok.entity.ReadingNote;
import com.dadok.entity.ShelfBook;
import com.dadok.entity.ShelfStatus;
import com.dadok.entity.User;
import com.dadok.repository.ReadingNoteRepository;
import com.dadok.repository.ShelfBookRepository;
import com.dadok.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.*;

// 독자 프로필 + 팔로우
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProfileService {

    static final int ACTIVITY_WEEKS = 26; // 독서 잔디: 최근 26주(약 반년)

    private final UserRepository userRepository;
    private final FollowRepository followRepository;
    private final ReadingNoteRepository readingNoteRepository;
    private final ShelfBookRepository shelfBookRepository;

    public ProfileResponseDTO getProfile(Long profileId, Long viewerId) {
        User user = find(profileId);
        boolean me = profileId.equals(viewerId);

        List<ShelfBook> shelf = shelfBookRepository.findAllByUserIdOrderByCreatedAtDesc(profileId);
        List<ShelfItem> reading = shelf.stream()
                .filter(s -> s.getStatus() == ShelfStatus.READING)
                .limit(8)
                .map(ProfileService::toItem)
                .toList();
        List<ShelfBook> finishedAll = shelfBookRepository.findAllByUserIdAndStatusOrderByFinishedDateDesc(profileId, ShelfStatus.FINISHED);
        List<ShelfItem> finished = finishedAll.stream().limit(12).map(ProfileService::toItem).toList();

        // 독서 잔디: 날짜 → 그날 쓴 기록 수
        LocalDate from = LocalDate.now().minusWeeks(ACTIVITY_WEEKS);
        List<LocalDate> dates = me
                ? readingNoteRepository.findReadDatesSince(profileId, from)
                : readingNoteRepository.findPublicReadDatesSince(profileId, from);
        Map<LocalDate, Integer> activity = new TreeMap<>();
        dates.forEach(d -> activity.merge(d, 1, Integer::sum));

        return new ProfileResponseDTO(
                user.getId(), user.getNickname(), user.getCreatedAt(), me,
                viewerId != null && !me && followRepository.existsByFollowerIdAndFolloweeId(viewerId, profileId),
                followRepository.countByFolloweeId(profileId),
                followRepository.countByFollowerId(profileId),
                readingNoteRepository.countByUserIdAndPublicNoteTrueAndHiddenFalse(profileId),
                finishedAll.size(), reading, finished, activity);
    }

    // 함께 읽는 독자 추천: 최근 공개 기록 200개 중 기록이 많은 독자 순 (나와 이미 팔로우한 사람은 빼고)
    public List<ReaderSuggestionDTO> suggestions(Long viewerId, int limit) {
        Set<Long> skip = new HashSet<>();
        if (viewerId != null) {
            skip.add(viewerId);
            skip.addAll(followRepository.findFolloweeIds(viewerId));
        }
        Map<Long, List<ReadingNote>> byWriter = new LinkedHashMap<>(); // 최신순이 유지된다
        for (ReadingNote n : readingNoteRepository.findTop200ByPublicNoteTrueAndHiddenFalseOrderByCreatedAtDesc()) {
            if (!skip.contains(n.getUser().getId())) {
                byWriter.computeIfAbsent(n.getUser().getId(), k -> new ArrayList<>()).add(n);
            }
        }
        return byWriter.values().stream()
                .sorted(Comparator.comparingInt((List<ReadingNote> l) -> l.size()).reversed())
                .limit(Math.min(Math.max(limit, 1), 10))
                .map(l -> new ReaderSuggestionDTO(l.get(0).getUser().getId(), l.get(0).getUser().getNickname(),
                        l.size(), l.get(0).getBookTitle()))
                .toList();
    }

    // 팔로우 → 바뀐 팔로워 수
    @Transactional
    public long follow(Long followerId, Long followeeId) {
        if (followerId.equals(followeeId)) throw new IllegalArgumentException("나 자신은 팔로우할 수 없어요.");
        User followee = find(followeeId);
        if (!followRepository.existsByFollowerIdAndFolloweeId(followerId, followeeId)) {
            User follower = userRepository.findById(followerId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
            followRepository.save(new Follow(follower, followee));
        }
        return followRepository.countByFolloweeId(followeeId);
    }

    @Transactional
    public long unfollow(Long followerId, Long followeeId) {
        followRepository.findByFollowerIdAndFolloweeId(followerId, followeeId).ifPresent(followRepository::delete);
        return followRepository.countByFolloweeId(followeeId);
    }

    private User find(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "독자를 찾을 수 없어요."));
    }

    private static ShelfItem toItem(ShelfBook s) {
        Book b = s.getBook();
        return new ShelfItem(s.getBookTitle(), b != null ? b.getIsbn() : null, b != null ? b.getAuthor() : null,
                b != null ? b.getThumbnailUrl() : null, s.getFinishedDate());
    }
}
