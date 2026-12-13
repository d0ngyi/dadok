package com.dadok.repository;

import com.dadok.entity.ReadingNote;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReadingNoteRepository extends JpaRepository<ReadingNote, Long> {

    // @EntityGraph: 노트를 가져올 때 연결된 책도 한 번에 같이 가져온다 (N+1 문제 방지)
    // 내 노트를 읽은 날짜 최신순으로 (같은 날이면 나중에 쓴 것이 위로)
    @EntityGraph(attributePaths = "book")
    List<ReadingNote> findAllByUserIdOrderByReadDateDescIdDesc(Long userId);

    // 공개 노트 최신 200개 (둘러보기 피드, 인기 책 집계에 사용)
    @EntityGraph(attributePaths = {"user", "book"})
    List<ReadingNote> findTop200ByPublicNoteTrueOrderByCreatedAtDesc();

    // ===== 피드 페이징 (Slice: 다음 페이지가 있는지만 알면 되므로 전체 개수를 세지 않아 Page 보다 가볍다) =====
    @EntityGraph(attributePaths = {"user", "book"})
    Slice<ReadingNote> findByPublicNoteTrue(Pageable pageable);

    @EntityGraph(attributePaths = {"user", "book"})
    Slice<ReadingNote> findByPublicNoteTrueAndFinishedTrue(Pageable pageable);

    @EntityGraph(attributePaths = {"user", "book"})
    Slice<ReadingNote> findByPublicNoteTrueAndBookIsbn(String isbn, Pageable pageable);

    @EntityGraph(attributePaths = {"user", "book"})
    Slice<ReadingNote> findByPublicNoteTrueAndFinishedTrueAndBookIsbn(String isbn, Pageable pageable);
}
