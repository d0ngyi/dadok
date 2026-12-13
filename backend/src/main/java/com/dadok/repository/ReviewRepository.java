package com.dadok.repository;

import com.dadok.entity.Review;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    // 한 책의 리뷰 최신순.
    // @EntityGraph 로 작성자(user)와 책(book)을 한 번의 쿼리로 같이 가져온다.
    // 이게 없으면 리뷰 N개마다 작성자를 따로 조회하는 N+1 문제가 생긴다. (show-sql 로그로 비교해 보세요)
    @EntityGraph(attributePaths = {"user", "book"})
    List<Review> findAllByBookIsbnOrderByCreatedAtDesc(String isbn);

    // 최근 리뷰 (메인 화면 슬라이드)
    @EntityGraph(attributePaths = {"user", "book"})
    List<Review> findTop30ByOrderByCreatedAtDesc();

    // 이 회원이 이 책에 이미 리뷰를 썼는지 (한 사람당 한 책에 리뷰 하나)
    boolean existsByUserIdAndBookId(Long userId, Long bookId);
}
