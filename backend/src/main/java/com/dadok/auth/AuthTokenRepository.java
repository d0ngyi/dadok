package com.dadok.auth;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface AuthTokenRepository extends JpaRepository<AuthToken, Long> {

    @EntityGraph(attributePaths = "user")
    Optional<AuthToken> findByTokenHashAndType(String tokenHash, AuthToken.Type type);

    // 새 링크를 보내면 같은 종류의 예전 링크는 못 쓰게 한다
    @Modifying
    @Query("update AuthToken t set t.usedAt = :now where t.user.id = :userId and t.type = :type and t.usedAt is null")
    void expireAll(@Param("userId") Long userId, @Param("type") AuthToken.Type type, @Param("now") LocalDateTime now);

    // 회원 탈퇴
    @Modifying
    @Query("delete from AuthToken t where t.user.id = :userId")
    void deleteAllByUserId(@Param("userId") Long userId);
}
