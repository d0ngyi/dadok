package com.dadok.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 연간 독서 목표 (회원 + 연도 하나당 한 줄). 예: 2026년에 24권
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "goal_year"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReadingGoal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // year 는 DB 예약어와 헷갈릴 수 있어 컬럼 이름을 goal_year 로
    @Column(name = "goal_year", nullable = false)
    private int year;

    // 목표 권수
    @Column(nullable = false)
    private int targetBooks;

    public ReadingGoal(User user, int year, int targetBooks) {
        this.user = user;
        this.year = year;
        this.targetBooks = targetBooks;
    }

    public void changeTarget(int targetBooks) {
        this.targetBooks = targetBooks;
    }
}
