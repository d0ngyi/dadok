package com.dadok.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

// "이 사람이 이 책을 다 읽었다" 기록 (회원 + 책 하나당 한 줄)
// 같은 책 판단 기준은 독서노트와 같다: ISBN 이 있으면 ISBN, 없으면 책 이름
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FinishedBook {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String isbn;

    @Column(nullable = false)
    private String bookTitle;

    // 완독한 날
    @Column(nullable = false)
    private LocalDate finishedDate;

    public FinishedBook(User user, String isbn, String bookTitle, LocalDate finishedDate) {
        this.user = user;
        this.isbn = isbn;
        this.bookTitle = bookTitle;
        this.finishedDate = finishedDate;
    }

    public void changeFinishedDate(LocalDate finishedDate) {
        this.finishedDate = finishedDate;
    }
}
