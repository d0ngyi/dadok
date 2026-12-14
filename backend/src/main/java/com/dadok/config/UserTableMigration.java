package com.dadok.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 이메일 회원가입을 추가하면서 users.kakao_id 가 "비어 있어도 되는" 칸이 됐다.
 * ddl-auto=update 는 새 칸은 만들어 주지만, 이미 있는 칸의 NOT NULL 은 풀어 주지 않는다.
 * 그래서 서버가 뜰 때 한 번 직접 풀어 준다. (이미 풀려 있으면 아무 일도 안 일어난다)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserTableMigration {

    private final JdbcTemplate jdbcTemplate;

    @EventListener(ApplicationReadyEvent.class)
    public void allowNullKakaoId() {
        try {
            jdbcTemplate.execute("ALTER TABLE users ALTER COLUMN kakao_id DROP NOT NULL");
        } catch (Exception e) {
            log.warn("users.kakao_id NOT NULL 해제를 건너뜀: {}", e.getMessage());
        }
    }
}
