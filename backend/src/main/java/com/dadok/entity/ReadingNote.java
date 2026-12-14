package com.dadok.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

// 개인 독서노트 한 장
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReadingNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 누구의 노트인지 (회원 한 명이 노트 여러 장)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 검색으로 고른 책이면 Book 과 연결된다. 직접 적은 책이면 null
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id")
    private Book book;

    // 책 이름 (검색에 없는 책도 적을 수 있게 문자열로도 저장)
    @Column(nullable = false)
    private String bookTitle;

    // 읽은 날짜
    @Column(nullable = false)
    private LocalDate readDate;

    // 읽은 페이지 (예: 120쪽까지 읽음). 안 적어도 된다.
    private Integer page;

    // 이 기록으로 책을 다 읽었는지 (기존 행은 false 로 채워지도록 default 지정)
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean finished;

    // 공개 기록인지 (true 면 둘러보기 피드와 책 상세 화면에 보인다). 기존 행은 비공개
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean publicNote;

    // 기록
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    // 신고가 3건 이상 쌓이면 자동으로 숨긴다 (둘러보기·리뷰 목록에서 빠짐, 작성자 본인에게는 그대로 보임)
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean hidden;

    public void hide() {
        this.hidden = true;
    }

    public ReadingNote(User user, Book book, String bookTitle, LocalDate readDate, Integer page, boolean finished, boolean publicNote, String content) {
        this.user = user;
        this.book = book;
        this.bookTitle = bookTitle;
        this.readDate = readDate;
        this.page = page;
        this.finished = finished;
        this.publicNote = publicNote;
        this.content = content;
        this.createdAt = LocalDateTime.now();
    }

    // 공개 / 비공개 바꾸기
    public void changeVisibility(boolean publicNote) {
        this.publicNote = publicNote;
    }

    // 기록 수정 (책은 그대로, 날짜·페이지·내용만)
    public void update(LocalDate readDate, Integer page, String content) {
        this.readDate = readDate;
        this.page = page;
        this.content = content;
    }

    // 완독 취소 시 "완독 기록" 표시도 같이 내린다
    public void unmarkFinished() {
        this.finished = false;
    }
}
