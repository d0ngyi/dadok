package com.dadok.service;

import com.dadok.dto.ReadingNoteCreateRequestDTO;
import com.dadok.dto.ReadingNoteUpdateRequestDTO;
import com.dadok.entity.Book;
import com.dadok.entity.ReadingNote;
import com.dadok.entity.User;
import com.dadok.repository.NoteLikeRepository;
import com.dadok.repository.ReadingNoteRepository;
import com.dadok.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ReadingNoteService {

    private final ReadingNoteRepository readingNoteRepository;
    private final UserRepository userRepository;
    private final BookService bookService;
    private final FinishedBookService finishedBookService;
    private final NoteLikeRepository noteLikeRepository;

    @Transactional
    public ReadingNote createNote(Long userId, ReadingNoteCreateRequestDTO dto) {
        // 검색에서 고른 책이면 DB에 등록(이미 있으면 그대로)하고 연결한다. 리뷰 작성과 같은 방식
        Book book = null;
        String bookTitle = dto.bookTitle();
        if (dto.book() != null && !isBlank(dto.book().isbn())) {
            book = bookService.registerBook(dto.book());
            bookTitle = book.getTitle();
        }

        // 필수 값 확인: 비어 있으면 400 Bad Request
        if (isBlank(bookTitle) || isBlank(dto.content()) || dto.readDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "책 이름, 읽은 날짜, 기록은 꼭 적어야 해요.");
        }
        if (dto.page() != null && dto.page() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "페이지는 0 이상이어야 해요.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        ReadingNote note = new ReadingNote(
                user,
                book,
                bookTitle.trim(),
                dto.readDate(),
                dto.page(),
                dto.finished(),
                dto.publicNote(),
                dto.content().trim()
        );
        ReadingNote saved = readingNoteRepository.save(note);

        // "완독" 으로 쓴 기록이면 완독 목록에도 올린다 (읽은 날짜 = 완독한 날)
        if (dto.finished()) {
            finishedBookService.markFinished(userId, book != null ? book.getIsbn() : null, bookTitle, dto.readDate());
        }
        return saved;
    }

    // 내 노트 전체
    public List<ReadingNote> findMyNotes(Long userId) {
        return readingNoteRepository.findAllByUserIdOrderByReadDateDescIdDesc(userId);
    }

    // 내 노트만 지울 수 있다. 남의 노트면 "없는 노트"처럼 404
    @Transactional
    public void deleteNote(Long userId, Long noteId) {
        ReadingNote note = readingNoteRepository.findById(noteId)
                .filter(n -> n.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        noteLikeRepository.deleteAllByNoteId(note.getId()); // 공감이 노트를 참조하고 있으니 먼저 지운다
        readingNoteRepository.delete(note);
    }

    // 공개 / 비공개 바꾸기 (내 노트만)
    @Transactional
    public ReadingNote changeVisibility(Long userId, Long noteId, boolean publicNote) {
        ReadingNote note = readingNoteRepository.findById(noteId)
                .filter(n -> n.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        note.changeVisibility(publicNote); // 변경 감지로 자동 UPDATE
        return note;
    }

    // 기록 수정 (내 노트만)
    @Transactional
    public ReadingNote updateNote(Long userId, Long noteId, ReadingNoteUpdateRequestDTO dto) {
        if (isBlank(dto.content()) || dto.readDate() == null) {
            throw new IllegalArgumentException("읽은 날짜와 기록은 꼭 적어야 해요.");
        }
        if (dto.page() != null && dto.page() < 0) {
            throw new IllegalArgumentException("페이지는 0 이상이어야 해요.");
        }
        ReadingNote note = readingNoteRepository.findById(noteId)
                .filter(n -> n.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        note.update(dto.readDate(), dto.page(), dto.content().trim());
        return note; // 변경 감지로 자동 UPDATE
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
