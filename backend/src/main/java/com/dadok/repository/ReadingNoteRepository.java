package com.dadok.repository;

import com.dadok.entity.ReadingNote;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface ReadingNoteRepository extends JpaRepository<ReadingNote, Long> {

    // @EntityGraph: 노트를 가져올 때 연결된 책도 한 번에 같이 가져온다 (N+1 문제 방지)
    // 내 노트를 읽은 날짜 최신순으로 (같은 날이면 나중에 쓴 것이 위로)
    @EntityGraph(attributePaths = "book")
    List<ReadingNote> findAllByUserIdOrderByReadDateDescIdDesc(Long userId);

    // 공개 노트 최신 200개 (둘러보기 피드, 인기 책 집계에 사용)
    @EntityGraph(attributePaths = {"user", "book"})
    List<ReadingNote> findTop200ByPublicNoteTrueAndHiddenFalseOrderByCreatedAtDesc();

    // ===== 피드 페이징 (Slice: 다음 페이지가 있는지만 알면 되므로 전체 개수를 세지 않아 Page 보다 가볍다) =====
    @EntityGraph(attributePaths = {"user", "book"})
    Slice<ReadingNote> findByPublicNoteTrueAndHiddenFalse(Pageable pageable);

    @EntityGraph(attributePaths = {"user", "book"})
    Slice<ReadingNote> findByPublicNoteTrueAndHiddenFalseAndFinishedTrue(Pageable pageable);

    @EntityGraph(attributePaths = {"user", "book"})
    Slice<ReadingNote> findByPublicNoteTrueAndHiddenFalseAndBookIsbn(String isbn, Pageable pageable);

    @EntityGraph(attributePaths = {"user", "book"})
    Slice<ReadingNote> findByPublicNoteTrueAndHiddenFalseAndFinishedTrueAndBookIsbn(String isbn, Pageable pageable);

    // 팔로잉 피드: 내가 팔로우하는 사람들의 공개 기록
    @EntityGraph(attributePaths = {"user", "book"})
    Slice<ReadingNote> findByPublicNoteTrueAndHiddenFalseAndUserIdIn(Collection<Long> userIds, Pageable pageable);

    // 프로필: 한 사람의 공개 기록
    @EntityGraph(attributePaths = {"user", "book"})
    Slice<ReadingNote> findByPublicNoteTrueAndHiddenFalseAndUserId(Long userId, Pageable pageable);

    long countByUserIdAndPublicNoteTrueAndHiddenFalse(Long userId);

    // 독서 잔디: 이 날짜부터 기록한 날짜들 (내 프로필은 전부, 다른 사람은 공개 기록만)
    @Query("select n.readDate from ReadingNote n where n.user.id = :userId and n.readDate >= :from")
    List<LocalDate> findReadDatesSince(@Param("userId") Long userId, @Param("from") LocalDate from);

    @Query("select n.readDate from ReadingNote n where n.user.id = :userId and n.readDate >= :from and n.publicNote = true and n.hidden = false")
    List<LocalDate> findPublicReadDatesSince(@Param("userId") Long userId, @Param("from") LocalDate from);

    // 회원 탈퇴: 이 회원 노트 번호들 (공감·신고를 먼저 지우기 위해)
    @Query("select n.id from ReadingNote n where n.user.id = :userId")
    List<Long> findIdsByUserId(@Param("userId") Long userId);

    @Modifying
    @Query("delete from ReadingNote n where n.user.id = :userId")
    void deleteAllByUserId(@Param("userId") Long userId);

    // 체험(예시) 독자의 공개 기록을 오래된 것부터: 진짜 사용자가 기록을 올릴 때마다 하나씩 숨긴다 (DemoRetirement)
    @Query("select n from ReadingNote n where n.publicNote = true and n.hidden = false"
            + " and ((n.user.kakaoId is not null and n.user.kakaoId < 0) or n.user.email = :demoEmail)"
            + " order by n.createdAt asc, n.id asc")
    List<ReadingNote> findDemoQueue(@Param("demoEmail") String demoEmail, Pageable pageable);
}
