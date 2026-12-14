package com.dadok.repository;

import com.dadok.entity.ShelfBook;
import com.dadok.entity.ShelfStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ShelfBookRepository extends JpaRepository<ShelfBook, Long> {

    // 내 책 전체 (상태 상관없이). 책 정보를 한 번에 가져와 N+1 방지
    @EntityGraph(attributePaths = "book")
    List<ShelfBook> findAllByUserIdOrderByCreatedAtDesc(Long userId);

    // 완독한 책 (통계, 완독 목록)
    @EntityGraph(attributePaths = "book")
    List<ShelfBook> findAllByUserIdAndStatusOrderByFinishedDateDesc(Long userId, ShelfStatus status);

    // 검색으로 고른 책 (ISBN 으로 찾기)
    Optional<ShelfBook> findByUserIdAndBookIsbn(Long userId, String isbn);

    // 직접 적은 책 (책 연결 없이 이름으로 찾기)
    Optional<ShelfBook> findByUserIdAndBookIsNullAndBookTitle(Long userId, String bookTitle);

    // 회원 탈퇴
    @Modifying
    @Query("delete from ShelfBook s where s.user.id = :userId")
    void deleteAllByUserId(@Param("userId") Long userId);
}
