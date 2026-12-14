package com.dadok.dto;

import com.dadok.entity.Book;
import com.dadok.entity.ReadingNote;

import java.time.LocalDate;
import java.time.LocalDateTime;

// 서버 → 프론트 : 다른 사람에게 보여주는 공개 노트 (작성자 닉네임 포함, 회원 번호 등은 빼고)
public record PublicNoteResponseDTO(
        Long id,
        Long writerId,         // 내 글인지 확인용 (신고 버튼을 숨기기 위해)
        String writerNickname,
        String bookTitle,
        String isbn,
        String author,
        String thumbnailUrl,
        LocalDate readDate,
        Integer page,
        boolean finished,
        String content,
        LocalDateTime createdAt,
        long likeCount,        // 공감 수
        boolean likedByMe,     // 내가 공감했는지 (로그인 안 했으면 false)
        long commentCount      // 댓글 수
) {
    public static PublicNoteResponseDTO from(ReadingNote note) {
        return from(note, 0, false, 0);
    }

    public static PublicNoteResponseDTO from(ReadingNote note, long likeCount, boolean likedByMe, long commentCount) {
        Book book = note.getBook();
        return new PublicNoteResponseDTO(
                note.getId(),
                note.getUser().getId(),
                note.getUser().getNickname(),
                note.getBookTitle(),
                book != null ? book.getIsbn() : null,
                book != null ? book.getAuthor() : null,
                book != null ? book.getThumbnailUrl() : null,
                note.getReadDate(),
                note.getPage(),
                note.isFinished(),
                note.getContent(),
                note.getCreatedAt(),
                likeCount,
                likedByMe,
                commentCount
        );
    }
}
