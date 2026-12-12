package com.dadok.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "users") // PostgreSQL에서 user는 예약어라서 테이블 이름을 users로 지정
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 카카오가 알려주는 회원 고유 번호. 같은 사람이 다시 로그인하면 이 값으로 찾는다.
    @Column(nullable = false, unique = true)
    private Long kakaoId;

    @Column(nullable = false)
    private String nickname;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public User(Long kakaoId, String nickname) {
        this.kakaoId = kakaoId;
        this.nickname = nickname;
        this.createdAt = LocalDateTime.now();
    }

    // 카카오에서 닉네임을 바꿨으면 로그인할 때 우리 쪽도 맞춰 준다.
    public void updateNickname(String nickname) {
        this.nickname = nickname;
    }
}
