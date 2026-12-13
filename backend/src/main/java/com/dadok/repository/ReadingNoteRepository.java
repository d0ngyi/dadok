package com.dadok.repository;

import com.dadok.entity.ReadingNote;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReadingNoteRepository extends JpaRepository<ReadingNote, Long> {

    // @EntityGraph: 노트를 가져올 때 연결된 책도 한 번에 같이 가져온다 (N+1 문제 방지)
    // 내 노트를 읽은 날짜 최신순으로 (같은 날이면 나중에 쓴 것이 위로)
    @EntityGraph(attributePaths = "book")
    List<ReadingNote> findAllByUserIdOrderByReadDateDescIdDesc(Long userId);
}
