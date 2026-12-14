package com.dadok.auth;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 비밀번호를 마구 넣어 보는 공격(무차별 대입)을 막는다.
 * 같은 이메일로 5번 연속 틀리면 10분 동안 로그인을 막는다. 성공하면 기록을 지운다.
 * (서버 메모리에만 기억하므로 서버를 다시 켜면 초기화된다. 개인 프로젝트에는 이 정도면 충분)
 */
@Component
public class LoginAttemptLimiter {

    static final int MAX_FAILURES = 5;
    static final Duration LOCK_TIME = Duration.ofMinutes(10);

    private record Attempt(int failures, Instant lockedUntil) {}

    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();
    private final Clock clock;

    public LoginAttemptLimiter() {
        this(Clock.systemUTC());
    }

    LoginAttemptLimiter(Clock clock) { // 테스트에서 시간을 조절할 수 있게
        this.clock = clock;
    }

    // 지금 막혀 있으면 남은 시간(분), 아니면 0
    public long lockedMinutes(String email) {
        Attempt attempt = attempts.get(email);
        if (attempt == null || attempt.lockedUntil() == null) return 0;
        Duration left = Duration.between(clock.instant(), attempt.lockedUntil());
        if (left.isNegative() || left.isZero()) {
            attempts.remove(email);
            return 0;
        }
        return Math.max(1, (left.toSeconds() + 59) / 60);
    }

    public void fail(String email) {
        attempts.compute(email, (key, old) -> {
            int failures = (old == null ? 0 : old.failures()) + 1;
            Instant lockedUntil = failures >= MAX_FAILURES ? clock.instant().plus(LOCK_TIME) : null;
            return new Attempt(failures, lockedUntil);
        });
    }

    public void succeed(String email) {
        attempts.remove(email);
    }
}
