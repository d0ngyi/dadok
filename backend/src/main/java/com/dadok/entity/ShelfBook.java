package com.dadok.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 내 책장에 꽂아 둔 책 (기록이 없어도 책장에 보이도록)
// 검색으로 고른 책이면 Book 과 연결, 직접 적은 책이면 이름만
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

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public ShelfBook(User user, Book book, String bookTitle) {
        this.user = user;
        this.book = book;
        this.bookTitle = bookTitle;
        this.createdAt = LocalDateTime.now();
    }
}
