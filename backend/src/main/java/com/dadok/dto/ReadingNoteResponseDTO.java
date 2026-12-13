package com.dadok.dto;

import com.dadok.entity.Book;
import com.dadok.entity.ReadingNote;

import java.time.LocalDate;
import java.time.LocalDateTime;

// 서버 → 프론트 : 독서노트 한 장 (연결된 책이 있으면 isbn, 저자, 표지도 같이)
public record ReadingNoteResponseDTO(
        Long id,
        String bookTitle,
        String isbn,
        String author,
        String thumbnailUrl,
        LocalDate readDate,
        Integer page,
        boolean finished,
        boolean publicNote,
        String content,
        LocalDateTime createdAt
) {
    public static ReadingNoteResponseDTO from(ReadingNote note) {
        Book book = note.getBook();
        return new ReadingNoteResponseDTO(
                note.getId(),
                note.getBookTitle(),
                book != null ? book.getIsbn() : null,
                book != null ? book.getAuthor() : null,
                book != null ? book.getThumbnailUrl() : null,
                note.getReadDate(),
                note.getPage(),
                note.isFinished(),
                note.isPublicNote(),
                note.getContent(),
                note.getCreatedAt()
        );
    }
}
