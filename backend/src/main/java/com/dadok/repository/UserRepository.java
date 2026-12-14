package com.dadok.repository;

import com.dadok.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByKakaoId(Long kakaoId);

    // 다른 사람이 이미 쓰는 닉네임인지 (나 자신은 빼고)
    boolean existsByNicknameAndIdNot(String nickname, Long id);

    boolean existsByNickname(String nickname);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
