package com.dadok.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 공개 독서노트에 누른 공감(❤️). 한 사람이 한 노트에 한 번만
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "note_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NoteLike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "note_id", nullable = false)
    private ReadingNote note;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public NoteLike(User user, ReadingNote note) {
        this.user = user;
        this.note = note;
        this.createdAt = LocalDateTime.now();
    }
}
