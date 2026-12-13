package com.dadok.repository;

import com.dadok.entity.ShelfBook;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShelfBookRepository extends JpaRepository<ShelfBook, Long> {

    @EntityGraph(attributePaths = "book")
    List<ShelfBook> findAllByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<ShelfBook> findByUserIdAndBookId(Long userId, Long bookId);

    Optional<ShelfBook> findByUserIdAndBookIsNullAndBookTitle(Long userId, String bookTitle);
}
