package com.dadok.repository;

import com.dadok.entity.NoteLike;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface NoteLikeRepository extends JpaRepository<NoteLike, Long> {

    Optional<NoteLike> findByUserIdAndNoteId(Long userId, Long noteId);

    long countByNoteId(Long noteId);

    // 노트 여러 개의 공감 수를 쿼리 한 번으로 [노트 번호, 개수] 목록으로 가져온다
    // (노트마다 count 쿼리를 날리면 N+1 이 되므로 group by 로 한 번에)
    @Query("select l.note.id, count(l) from NoteLike l where l.note.id in :noteIds group by l.note.id")
    List<Object[]> countByNoteIds(@Param("noteIds") Collection<Long> noteIds);

    // 이 노트들 중에서 내가 공감한 노트 번호들
    @Query("select l.note.id from NoteLike l where l.user.id = :userId and l.note.id in :noteIds")
    List<Long> findLikedNoteIds(@Param("userId") Long userId, @Param("noteIds") Collection<Long> noteIds);

    // 알림: 내 노트에 다른 사람이 누른 공감 (최신순)
    @EntityGraph(attributePaths = {"user", "note"})
    @Query("select l from NoteLike l where l.note.user.id = :userId and l.user.id <> :userId order by l.createdAt desc")
    List<NoteLike> findOnMyNotes(@Param("userId") Long userId, Pageable pageable);

    // 노트를 지울 때 그 노트의 공감도 같이 지운다
    @Modifying
    @Query("delete from NoteLike l where l.note.id = :noteId")
    void deleteAllByNoteId(@Param("noteId") Long noteId);

    // 회원 탈퇴: 내가 누른 공감 + 내 노트에 달린 공감
    @Modifying
    @Query("delete from NoteLike l where l.user.id = :userId or l.note.id in :noteIds")
    void deleteAllByUserIdOrNoteIdIn(@Param("userId") Long userId, @Param("noteIds") Collection<Long> noteIds);
}
