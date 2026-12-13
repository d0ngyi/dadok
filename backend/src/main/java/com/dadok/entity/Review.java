package com.dadok.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    // 리뷰를 쓴 회원. Book과 같은 방식으로 DB에는 user_id(회원 번호)만 저장된다.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String oneLineReview;

    @Column(nullable = false)
    private int rating; // (1~10) / 2

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private boolean spoiler;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime updatedAt;


    public Review(Book book, User user, String oneLineReview, int rating, String content, boolean spoiler) {
        this.book = book;
        this.user = user;
        this.oneLineReview = oneLineReview;
        this.rating = rating;
        this.content = content;
        this.spoiler = spoiler;
        this.createdAt = LocalDateTime.now();
    }

    // 리뷰 수정 (책과 작성자는 바꿀 수 없다)
    public void update(String oneLineReview, int rating, String content, boolean spoiler) {
        this.oneLineReview = oneLineReview;
        this.rating = rating;
        this.content = content;
        this.spoiler = spoiler;
        this.updatedAt = LocalDateTime.now();
    }
}
