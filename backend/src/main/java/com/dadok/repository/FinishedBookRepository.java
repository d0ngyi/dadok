package com.dadok.repository;

import com.dadok.entity.FinishedBook;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FinishedBookRepository extends JpaRepository<FinishedBook, Long> {

    List<FinishedBook> findAllByUserIdOrderByFinishedDateDesc(Long userId);

    // 검색으로 고른 책 (ISBN 으로 찾기)
    Optional<FinishedBook> findByUserIdAndIsbn(Long userId, String isbn);

    // 직접 적은 책 (ISBN 없이 이름으로 찾기)
    Optional<FinishedBook> findByUserIdAndIsbnIsNullAndBookTitle(Long userId, String bookTitle);
}
