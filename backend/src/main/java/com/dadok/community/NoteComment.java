package com.dadok.community;

import com.dadok.entity.ReadingNote;
import com.dadok.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 공개 독서노트에 단 댓글
@Entity
@Table(indexes = @Index(columnList = "note_id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NoteComment {

    public static final int MAX_LENGTH = 500;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "note_id", nullable = false)
    private ReadingNote note;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = MAX_LENGTH)
    private String content;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public NoteComment(ReadingNote note, User user, String content) {
        this.note = note;
        this.user = user;
        this.content = content;
        this.createdAt = LocalDateTime.now();
    }
}
