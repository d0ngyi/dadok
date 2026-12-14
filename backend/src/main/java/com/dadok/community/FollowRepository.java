package com.dadok.community;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FollowRepository extends JpaRepository<Follow, Long> {

    Optional<Follow> findByFollowerIdAndFolloweeId(Long followerId, Long followeeId);

    boolean existsByFollowerIdAndFolloweeId(Long followerId, Long followeeId);

    long countByFolloweeId(Long followeeId);   // 팔로워 수

    long countByFollowerId(Long followerId);   // 팔로잉 수

    // 내가 팔로우하는 사람들의 번호 (팔로잉 피드용)
    @Query("select f.followee.id from Follow f where f.follower.id = :followerId")
    List<Long> findFolloweeIds(@Param("followerId") Long followerId);

    // 알림: 나를 새로 팔로우한 사람 (최신순)
    @EntityGraph(attributePaths = "follower")
    List<Follow> findByFolloweeIdOrderByCreatedAtDesc(Long followeeId, Pageable pageable);

    // 회원 탈퇴: 내가 한 팔로우 + 나를 한 팔로우
    @Modifying
    @Query("delete from Follow f where f.follower.id = :userId or f.followee.id = :userId")
    void deleteAllByUser(@Param("userId") Long userId);
}
