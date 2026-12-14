package com.dadok.auth;

import com.dadok.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 메일로 보내는 일회용 링크의 토큰 (이메일 인증, 비밀번호 재설정)
 * - 토큰 원문은 메일에만 있고, DB 에는 SHA-256 으로 바꾼 값만 저장한다 → DB 가 새어 나가도 링크를 만들 수 없다
 * - 정해진 시간이 지나거나 한 번 쓰면 다시 못 쓴다
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(indexes = @Index(columnList = "tokenHash", unique = true))
public class AuthToken {

    public enum Type { VERIFY_EMAIL, RESET_PASSWORD }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Type type;

    @Column(nullable = false, length = 64)
    private String tokenHash;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    private LocalDateTime usedAt;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public AuthToken(User user, Type type, String tokenHash, LocalDateTime expiresAt) {
        this.user = user;
        this.type = type;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
        this.createdAt = LocalDateTime.now();
    }

    public boolean usable(LocalDateTime now) {
        return usedAt == null && now.isBefore(expiresAt);
    }

    public void use() {
        this.usedAt = LocalDateTime.now();
    }
}
