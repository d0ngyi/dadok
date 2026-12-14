package com.dadok.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 예전 구조 → 새 구조로 데이터 옮기기 (서버가 뜰 때 한 번)
 *
 * 예전: 책장(shelf_book), 완독(finished_book), 읽고 싶은 책(wish_book) 이 따로 저장됨
 * 지금: shelf_book 한 표에 status(WISH / READING / FINISHED) 로 저장
 *
 * 안전장치
 *  1. 옮기기 전에 finished_book_backup, wish_book_backup 표로 그대로 복사해 둔다 (지우지 않음)
 *  2. 전부 한 트랜잭션: 중간에 실패하면 아무것도 바뀌지 않는다
 *  3. 옮긴 줄은 예전 표에서 지운다 → 서버를 다시 켜도 두 번 옮기지 않는다
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LegacyBookStatusMigration {

    private final JdbcTemplate jdbc;
    private final TransactionTemplate tx;

    @Order(10)
    @EventListener(ApplicationReadyEvent.class)
    public void migrate() {
        try {
            tx.executeWithoutResult(status -> {
                // 상태 칸이 비어 있는 예전 책장 줄은 '읽는 중'
                jdbc.update("UPDATE shelf_book SET status = 'READING' WHERE status IS NULL");
                int finished = tableExists("finished_book") ? migrateFinished() : 0;
                int wishes = tableExists("wish_book") ? migrateWishes() : 0;
                if (finished + wishes > 0) {
                    log.info("[데이터 옮기기] 완독 {}권, 읽고 싶은 책 {}권을 '내 책'으로 옮겼어요. (백업: *_backup 표)", finished, wishes);
                }
            });
        } catch (Exception e) {
            log.error("[데이터 옮기기] 실패해서 아무것도 바꾸지 않았어요: {}", e.getMessage(), e);
        }
    }

    private int migrateFinished() {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT id, user_id, isbn, book_title, finished_date FROM finished_book");
        if (rows.isEmpty()) return 0;
        jdbc.execute("CREATE TABLE IF NOT EXISTS finished_book_backup AS SELECT * FROM finished_book WITH NO DATA");
        jdbc.update("INSERT INTO finished_book_backup SELECT * FROM finished_book");

        for (Map<String, Object> row : rows) {
            long userId = ((Number) row.get("user_id")).longValue();
            String isbn = (String) row.get("isbn");
            String title = (String) row.get("book_title");
            LocalDate date = ((Date) row.get("finished_date")).toLocalDate();

            Long bookId = isbn == null ? null : jdbc.query("SELECT id FROM book WHERE isbn = ?",
                    rs -> rs.next() ? rs.getLong(1) : null, isbn);
            Long shelfId = findShelf(userId, bookId, title);
            if (shelfId != null) {
                jdbc.update("UPDATE shelf_book SET status = 'FINISHED', finished_date = ? WHERE id = ?", date, shelfId);
            } else {
                jdbc.update("INSERT INTO shelf_book (user_id, book_id, book_title, status, finished_date, created_at) "
                        + "VALUES (?, ?, ?, 'FINISHED', ?, now())", userId, bookId, title, date);
            }
        }
        jdbc.update("DELETE FROM finished_book");
        return rows.size();
    }

    private int migrateWishes() {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT w.user_id, w.book_id, w.created_at, b.title FROM wish_book w JOIN book b ON b.id = w.book_id");
        if (rows.isEmpty()) return 0;
        jdbc.execute("CREATE TABLE IF NOT EXISTS wish_book_backup AS SELECT * FROM wish_book WITH NO DATA");
        jdbc.update("INSERT INTO wish_book_backup SELECT * FROM wish_book");

        int moved = 0;
        for (Map<String, Object> row : rows) {
            long userId = ((Number) row.get("user_id")).longValue();
            long bookId = ((Number) row.get("book_id")).longValue();
            // 이미 책장에 있는 책(읽는 중/완독)이면 그 상태가 더 앞선 단계라 그대로 둔다
            if (findShelf(userId, bookId, null) == null) {
                jdbc.update("INSERT INTO shelf_book (user_id, book_id, book_title, status, created_at) VALUES (?, ?, ?, 'WISH', ?)",
                        userId, bookId, row.get("title"), row.get("created_at"));
                moved++;
            }
        }
        jdbc.update("DELETE FROM wish_book");
        return moved;
    }

    private Long findShelf(long userId, Long bookId, String title) {
        return bookId != null
                ? jdbc.query("SELECT id FROM shelf_book WHERE user_id = ? AND book_id = ?",
                        rs -> rs.next() ? rs.getLong(1) : null, userId, bookId)
                : jdbc.query("SELECT id FROM shelf_book WHERE user_id = ? AND book_id IS NULL AND book_title = ?",
                        rs -> rs.next() ? rs.getLong(1) : null, userId, title);
    }

    private boolean tableExists(String name) {
        return Boolean.TRUE.equals(jdbc.queryForObject("SELECT to_regclass(?) IS NOT NULL", Boolean.class, name));
    }
}
