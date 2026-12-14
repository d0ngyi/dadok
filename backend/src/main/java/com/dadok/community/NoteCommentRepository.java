package com.dadok.community;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface NoteCommentRepository extends JpaRepository<NoteComment, Long> {

    // 한 노트의 댓글 (오래된 것부터, 쓴 사람 닉네임까지 한 번에)
    @EntityGraph(attributePaths = "user")
    List<NoteComment> findAllByNoteIdOrderByCreatedAtAscIdAsc(Long noteId);

    // 노트 여러 개의 댓글 수를 한 번에 [노트 번호, 개수]
    @Query("select c.note.id, count(c) from NoteComment c where c.note.id in :noteIds group by c.note.id")
    List<Object[]> countByNoteIds(@Param("noteIds") Collection<Long> noteIds);

    // 알림: 내 노트에 다른 사람이 단 댓글 (최신순)
    @EntityGraph(attributePaths = {"user", "note"})
    @Query("select c from NoteComment c where c.note.user.id = :userId and c.user.id <> :userId order by c.createdAt desc")
    List<NoteComment> findOnMyNotes(@Param("userId") Long userId, Pageable pageable);

    @Modifying
    @Query("delete from NoteComment c where c.note.id = :noteId")
    void deleteAllByNoteId(@Param("noteId") Long noteId);

    // 회원 탈퇴: 내가 쓴 댓글 + 내 노트에 달린 댓글
    @Modifying
    @Query("delete from NoteComment c where c.user.id = :userId or c.note.id in :noteIds")
    void deleteAllByUserIdOrNoteIdIn(@Param("userId") Long userId, @Param("noteIds") Collection<Long> noteIds);
}
