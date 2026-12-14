package com.dadok.service;

import com.dadok.community.FollowRepository;
import com.dadok.community.NoteCommentRepository;
import com.dadok.dto.FeedHighlightsResponseDTO;
import com.dadok.dto.FeedPageResponseDTO;
import com.dadok.dto.FeedHighlightsResponseDTO.TrendingBook;
import com.dadok.dto.PublicNoteResponseDTO;
import com.dadok.entity.Book;
import com.dadok.entity.NoteLike;
import com.dadok.entity.ReadingNote;
import com.dadok.entity.User;
import com.dadok.repository.NoteLikeRepository;
import com.dadok.repository.ReadingNoteRepository;
import com.dadok.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

// 둘러보기 피드: 공개 노트 목록, 공감, 하이라이트(오늘의 기록, 인기 책, 이번 주 완독)
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class FeedService {

    private final ReadingNoteRepository readingNoteRepository;
    private final NoteLikeRepository noteLikeRepository;
    private final UserRepository userRepository;
    private final NoteCommentRepository commentRepository;
    private final FollowRepository followRepository;

    /**
     * 공개 노트 한 페이지
     * @param sort     latest(최신) | finished(완독 기록만) | popular(공감 많은 순) | following(내가 팔로우한 독자)
     * @param isbn     있으면 그 책의 기록만
     * @param writerId 있으면 그 독자의 기록만 (프로필 화면)
     * @param userId   로그인했으면 내 번호 (내가 공감했는지 표시용), 아니면 null
     */
    public FeedPageResponseDTO getPublicNotes(String isbn, String sort, Long writerId, Long userId, int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), 50); // 한 번에 너무 많이 달라고 하지 못하게
        boolean byBook = isbn != null && !isbn.isBlank();
        PageRequest latestFirst = PageRequest.of(page, safeSize, Sort.by(Sort.Direction.DESC, "createdAt", "id"));

        // 한 독자의 공개 기록 (프로필)
        if (writerId != null) {
            Slice<ReadingNote> slice = readingNoteRepository.findByPublicNoteTrueAndHiddenFalseAndUserId(writerId, latestFirst);
            return new FeedPageResponseDTO(toDtos(slice.getContent(), userId), page, slice.hasNext());
        }

        // 팔로잉: 내가 팔로우한 독자들의 기록만 (로그인 필요)
        if ("following".equals(sort)) {
            if (userId == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
            List<Long> followees = followRepository.findFolloweeIds(userId);
            if (followees.isEmpty()) return new FeedPageResponseDTO(List.of(), page, false);
            Slice<ReadingNote> slice = readingNoteRepository.findByPublicNoteTrueAndHiddenFalseAndUserIdIn(followees, latestFirst);
            return new FeedPageResponseDTO(toDtos(slice.getContent(), userId), page, slice.hasNext());
        }

        if ("popular".equals(sort)) {
            // 인기순은 공감 수로 정렬해야 해서, 최근 200개 안에서 정렬한 뒤 잘라서 준다
            List<ReadingNote> recent = readingNoteRepository.findTop200ByPublicNoteTrueAndHiddenFalseOrderByCreatedAtDesc().stream()
                    .filter(n -> !byBook || (n.getBook() != null && isbn.equals(n.getBook().getIsbn())))
                    .toList();
            List<PublicNoteResponseDTO> sorted = toDtos(recent, userId).stream()
                    .sorted(Comparator.comparingLong(PublicNoteResponseDTO::likeCount).reversed()
                            .thenComparing(PublicNoteResponseDTO::createdAt, Comparator.reverseOrder()))
                    .toList();
            int from = Math.min(page * safeSize, sorted.size());
            int to = Math.min(from + safeSize, sorted.size());
            return new FeedPageResponseDTO(sorted.subList(from, to), page, to < sorted.size());
        }

        // 최신 / 완독: DB 에서 필요한 만큼만 (LIMIT/OFFSET) 가져온다
        PageRequest pageable = latestFirst;
        boolean finishedOnly = "finished".equals(sort);
        Slice<ReadingNote> slice;
        if (byBook) {
            slice = finishedOnly
                    ? readingNoteRepository.findByPublicNoteTrueAndHiddenFalseAndFinishedTrueAndBookIsbn(isbn, pageable)
                    : readingNoteRepository.findByPublicNoteTrueAndHiddenFalseAndBookIsbn(isbn, pageable);
        } else {
            slice = finishedOnly
                    ? readingNoteRepository.findByPublicNoteTrueAndHiddenFalseAndFinishedTrue(pageable)
                    : readingNoteRepository.findByPublicNoteTrueAndHiddenFalse(pageable);
        }
        return new FeedPageResponseDTO(toDtos(slice.getContent(), userId), page, slice.hasNext());
    }

    // 공개 기록 하나 (공유 링크 /n/{id}) — 비공개거나 숨겨진 글이면 404
    public PublicNoteResponseDTO getPublicNote(Long noteId, Long userId) {
        ReadingNote note = readingNoteRepository.findById(noteId)
                .filter(n -> n.isPublicNote() && !n.isHidden())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "글을 찾을 수 없어요."));
        return toDtos(List.of(note), userId).get(0);
    }

    public FeedHighlightsResponseDTO getHighlights(Long userId) {
        List<ReadingNote> recent = readingNoteRepository.findTop200ByPublicNoteTrueAndHiddenFalseOrderByCreatedAtDesc();
        List<PublicNoteResponseDTO> dtos = toDtos(recent, userId);
        LocalDate weekAgo = LocalDate.now().minusDays(7);

        // 오늘의 기록: 최근 일주일 안에서 공감이 가장 많은 기록 (같으면 내용이 긴 것) → 없으면 최신 기록
        PublicNoteResponseDTO today = dtos.stream()
                .filter(n -> !n.readDate().isBefore(weekAgo))
                .max(Comparator.comparingLong(PublicNoteResponseDTO::likeCount)
                        .thenComparingInt(n -> n.content().length()))
                .orElse(dtos.isEmpty() ? null : dtos.get(0));

        // 인기 책: ISBN 별로 묶어서 기록 수가 많은 순 TOP 5
        Map<String, List<ReadingNote>> byBook = recent.stream()
                .filter(n -> n.getBook() != null)
                .collect(Collectors.groupingBy(n -> n.getBook().getIsbn()));
        List<TrendingBook> trending = byBook.values().stream()
                .sorted(Comparator.comparingInt((List<ReadingNote> l) -> l.size()).reversed())
                .limit(5)
                .map(list -> {
                    Book book = list.get(0).getBook();
                    int readers = (int) list.stream().map(n -> n.getUser().getId()).distinct().count();
                    return new TrendingBook(book.getIsbn(), book.getTitle(), book.getAuthor(),
                            book.getThumbnailUrl(), list.size(), readers);
                })
                .toList();

        // 이번 주 완독 기록 (최대 8개)
        List<PublicNoteResponseDTO> finishers = dtos.stream()
                .filter(PublicNoteResponseDTO::finished)
                .filter(n -> !n.readDate().isBefore(weekAgo))
                .limit(8)
                .toList();

        return new FeedHighlightsResponseDTO(today, trending, finishers);
    }

    // 공감 누르기 / 취소 → 바뀐 공감 수를 돌려준다
    @Transactional
    public long like(Long userId, Long noteId) {
        ReadingNote note = readingNoteRepository.findById(noteId)
                .filter(n -> n.isPublicNote() && !n.isHidden()) // 공개 노트에만 (숨겨진 글 제외)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "글을 찾을 수 없어요."));
        if (noteLikeRepository.findByUserIdAndNoteId(userId, noteId).isEmpty()) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
            noteLikeRepository.save(new NoteLike(user, note));
        }
        return noteLikeRepository.countByNoteId(noteId);
    }

    @Transactional
    public long unlike(Long userId, Long noteId) {
        noteLikeRepository.findByUserIdAndNoteId(userId, noteId).ifPresent(noteLikeRepository::delete);
        return noteLikeRepository.countByNoteId(noteId);
    }

    // 노트 목록 → DTO (공감 수, 내가 공감했는지, 댓글 수를 쿼리 세 번으로 한꺼번에 붙인다)
    private List<PublicNoteResponseDTO> toDtos(List<ReadingNote> notes, Long userId) {
        if (notes.isEmpty()) return List.of();
        List<Long> ids = notes.stream().map(ReadingNote::getId).toList();

        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : noteLikeRepository.countByNoteIds(ids)) {
            counts.put((Long) row[0], (Long) row[1]);
        }
        Set<Long> liked = userId != null ? new HashSet<>(noteLikeRepository.findLikedNoteIds(userId, ids)) : Set.of();
        Map<Long, Long> comments = new HashMap<>();
        for (Object[] row : commentRepository.countByNoteIds(ids)) {
            comments.put((Long) row[0], (Long) row[1]);
        }

        return notes.stream()
                .map(n -> PublicNoteResponseDTO.from(n, counts.getOrDefault(n.getId(), 0L), liked.contains(n.getId()),
                        comments.getOrDefault(n.getId(), 0L)))
                .toList();
    }
}
