package com.dadok.repository;

import com.dadok.entity.Review;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    // 한 책의 리뷰 최신순.
    // @EntityGraph 로 작성자(user)와 책(book)을 한 번의 쿼리로 같이 가져온다.
    // 이게 없으면 리뷰 N개마다 작성자를 따로 조회하는 N+1 문제가 생긴다. (show-sql 로그로 비교해 보세요)
    @EntityGraph(attributePaths = {"user", "book"})
    List<Review> findAllByBookIsbnAndHiddenFalseOrderByCreatedAtDesc(String isbn);

    // 최근 리뷰 (메인 화면 슬라이드)
    @EntityGraph(attributePaths = {"user", "book"})
    List<Review> findTop30ByHiddenFalseOrderByCreatedAtDesc();

    // 이 회원이 이 책에 이미 리뷰를 썼는지 (한 사람당 한 책에 리뷰 하나)
    boolean existsByUserIdAndBookId(Long userId, Long bookId);

    // 회원 탈퇴: 이 회원 리뷰 번호들 (신고를 먼저 지우기 위해)
    @Query("select r.id from Review r where r.user.id = :userId")
    List<Long> findIdsByUserId(@Param("userId") Long userId);

    // 회원 탈퇴
    @Modifying
    @Query("delete from Review r where r.user.id = :userId")
    void deleteAllByUserId(@Param("userId") Long userId);

    // 체험(예시) 독자의 리뷰를 오래된 것부터 (DemoRetirement)
    @Query("select r from Review r where r.hidden = false"
            + " and ((r.user.kakaoId is not null and r.user.kakaoId < 0) or r.user.email = :demoEmail)"
            + " order by r.createdAt asc, r.id asc")
    List<Review> findDemoQueue(@Param("demoEmail") String demoEmail, org.springframework.data.domain.Pageable pageable);
}
