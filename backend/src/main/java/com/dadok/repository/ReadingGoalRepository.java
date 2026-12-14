package com.dadok.repository;

import com.dadok.entity.ReadingGoal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;

import java.util.Optional;

public interface ReadingGoalRepository extends JpaRepository<ReadingGoal, Long> {

    Optional<ReadingGoal> findByUserIdAndYear(Long userId, int year);

    // 회원 탈퇴
    @Modifying
    @Query("delete from ReadingGoal x where x.user.id = :userId")
    void deleteAllByUserId(@Param("userId") Long userId);
}
