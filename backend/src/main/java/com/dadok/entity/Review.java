package com.dadok.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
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

    @Column(nullable = false)
    private String writer;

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


    public Review( Book book, String writer, String oneLineReview, int rating, String content, boolean spoiler) {
        this.book = book;
        this.writer = writer;
        this.oneLineReview = oneLineReview;
        this.rating = rating;
        this.content = content;
        this.spoiler = spoiler;
        this.createdAt = LocalDateTime.now();
    }
}
