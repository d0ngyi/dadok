package com.dadok.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * "내 책" 한 권. 회원 + 책 하나당 한 줄이고, 상태(읽고 싶음 / 읽는 중 / 완독)를 같이 가진다.
 * 읽고 싶은 책, 완독 목록도 모두 이 표 하나에서 상태로 구분한다 → 한 책의 상태가 두 군데에 따로 저장될 일이 없다.
 * 검색으로 고른 책이면 Book 과 연결, 직접 적은 책이면 이름만.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShelfBook {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id")
    private Book book;

    @Column(nullable = false)
    private String bookTitle;

    // 기존 줄에 새 칸을 붙여야 해서 DB 에서는 빈 값을 허용하고, 비어 있으면 '읽는 중'으로 본다 (getStatus 참고)
    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private ShelfStatus status;

    // 완독한 날 (완독일 때만)
    private LocalDate finishedDate;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public ShelfBook(User user, Book book, String bookTitle, ShelfStatus status) {
        this.user = user;
        this.book = book;
        this.bookTitle = bookTitle;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }

    public ShelfStatus getStatus() {
        return status != null ? status : ShelfStatus.READING;
    }

    public String getIsbn() {
        return book != null ? book.getIsbn() : null;
    }

    public void startReading() {
        this.status = ShelfStatus.READING;
        this.finishedDate = null;
    }

    public void finish(LocalDate date) {
        this.status = ShelfStatus.FINISHED;
        this.finishedDate = date;
    }

    public void wish() {
        this.status = ShelfStatus.WISH;
        this.finishedDate = null;
    }
}
