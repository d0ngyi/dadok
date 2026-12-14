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
    // 이메일로 가입한 사람은 null
    @Column(unique = true)
    private Long kakaoId;

    // 이메일 회원가입: 로그인 아이디 (카카오로 가입한 사람은 null)
    @Column(unique = true)
    private String email;

    // 이메일 회원가입: 비밀번호를 BCrypt 로 암호화한 값. 원래 비밀번호는 어디에도 저장하지 않는다.
    private String password;

    @Column(nullable = false)
    private String nickname;

    // 사용자가 우리 서비스에서 닉네임을 직접 정했는지
    // false 면 카카오 닉네임을 임시로 쓰는 중 → 프론트가 닉네임 설정 화면을 띄운다
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean nicknameSet;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    // 이메일 인증을 마쳤는지 (카카오 회원은 상관없음). 기존 회원 줄이 있어도 표에 칸을 더할 수 있게 기본값 false
    @Column(nullable = false, columnDefinition = "boolean not null default false")
    private boolean emailVerified;

    // 개인정보 수집·이용 동의와 만 14세 이상 확인을 받은 때 (이메일 가입)
    private LocalDateTime termsAgreedAt;

    // 알림을 마지막으로 열어 본 때. 이보다 나중에 생긴 공감·댓글·팔로우가 '새 알림'
    private LocalDateTime notificationsReadAt;

    public User(Long kakaoId, String nickname) {
        this.kakaoId = kakaoId;
        this.nickname = nickname;
        this.createdAt = LocalDateTime.now();
    }

    // 이메일로 가입한 회원. 가입할 때 닉네임을 직접 정하므로 nicknameSet = true
    public static User ofEmail(String email, String encodedPassword, String nickname) {
        User user = new User(null, nickname);
        user.email = email;
        user.password = encodedPassword;
        user.nicknameSet = true;
        user.termsAgreedAt = LocalDateTime.now();
        return user;
    }

    public void verifyEmail() {
        this.emailVerified = true;
    }

    public void markNotificationsRead() {
        this.notificationsReadAt = LocalDateTime.now();
    }

    public void changePassword(String encodedPassword) {
        this.password = encodedPassword;
    }

    // 카카오에서 닉네임을 바꿨으면 로그인할 때 우리 쪽도 맞춰 준다. (직접 정한 닉네임이 없을 때만)
    public void updateNickname(String nickname) {
        if (!nicknameSet) {
            this.nickname = nickname;
        }
    }

    // 사용자가 직접 닉네임을 정한다. 이후로는 카카오 닉네임으로 덮어쓰지 않는다.
    public void changeNickname(String nickname) {
        this.nickname = nickname;
        this.nicknameSet = true;
    }
}
