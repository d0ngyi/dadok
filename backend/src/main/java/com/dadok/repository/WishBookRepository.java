package com.dadok.repository;

import com.dadok.entity.WishBook;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WishBookRepository extends JpaRepository<WishBook, Long> {

    // 책 정보도 한 번에 (N+1 방지)
    @EntityGraph(attributePaths = "book")
    List<WishBook> findAllByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<WishBook> findByUserIdAndBookId(Long userId, Long bookId);
}
