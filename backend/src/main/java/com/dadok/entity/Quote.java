package com.dadok.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 문장 수집: 책에서 마음에 든 한 문장을 따로 모아 둔다
// 검색으로 고른 책이면 Book 과 연결, 직접 적은 책이면 이름만 (ShelfBook 과 같은 방식)
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Quote {

    public static final int MAX_LENGTH = 300; // 한 문장이라기엔 길어도 한 문단까지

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

    @Column(nullable = false, length = MAX_LENGTH)
    private String content;

    private Integer page; // 몇 쪽에 있던 문장인지 (선택)

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public Quote(User user, Book book, String bookTitle, String content, Integer page) {
        this.user = user;
        this.book = book;
        this.bookTitle = bookTitle;
        this.content = content;
        this.page = page;
        this.createdAt = LocalDateTime.now();
    }
}
