package com.dadok.service;

import com.dadok.entity.FinishedBook;
import com.dadok.entity.ReadingNote;
import com.dadok.entity.User;
import com.dadok.repository.FinishedBookRepository;
import com.dadok.repository.ReadingNoteRepository;
import com.dadok.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class FinishedBookService {

    private final FinishedBookRepository finishedBookRepository;
    private final UserRepository userRepository;
    private final ReadingNoteRepository readingNoteRepository;

    public List<FinishedBook> findMyFinishedBooks(Long userId) {
        return finishedBookRepository.findAllByUserIdOrderByFinishedDateDesc(userId);
    }

    // 완독 처리. 이미 완독한 책이면 날짜만 바꾼다 (한 책에 한 줄만 유지)
    @Transactional
    public FinishedBook markFinished(Long userId, String isbn, String bookTitle, LocalDate finishedDate) {
        if (bookTitle == null || bookTitle.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "책 이름이 필요해요.");
        }
        LocalDate date = finishedDate != null ? finishedDate : LocalDate.now();
        String cleanIsbn = (isbn == null || isbn.isBlank()) ? null : isbn;

        Optional<FinishedBook> existing = cleanIsbn != null
                ? finishedBookRepository.findByUserIdAndIsbn(userId, cleanIsbn)
                : finishedBookRepository.findByUserIdAndIsbnIsNullAndBookTitle(userId, bookTitle.trim());

        if (existing.isPresent()) {
            existing.get().changeFinishedDate(date); // 변경 감지(dirty checking)로 자동 UPDATE
            return existing.get();
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return finishedBookRepository.save(new FinishedBook(user, cleanIsbn, bookTitle.trim(), date));
    }

    // 완독 취소 (내 것만)
    @Transactional
    public void cancel(Long userId, Long id) {
        FinishedBook finishedBook = finishedBookRepository.findById(id)
                .filter(f -> f.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        // "책이 완독인지"의 기준은 FinishedBook 하나다.
        // 완독을 취소하면 그 책의 노트에 붙어 있던 "완독" 표시도 같이 내려서 둘이 어긋나지 않게 한다.
        readingNoteRepository.findAllByUserIdOrderByReadDateDescIdDesc(userId).stream()
                .filter(n -> n.isFinished() && isSameBook(n, finishedBook))
                .forEach(ReadingNote::unmarkFinished); // 변경 감지로 자동 UPDATE
        finishedBookRepository.delete(finishedBook);
    }

    // 같은 책인지: ISBN 이 있으면 ISBN 으로, 없으면 (책 연결이 없는 노트끼리) 이름으로
    private boolean isSameBook(ReadingNote note, FinishedBook finishedBook) {
        if (finishedBook.getIsbn() != null) {
            return note.getBook() != null && finishedBook.getIsbn().equals(note.getBook().getIsbn());
        }
        return note.getBook() == null && finishedBook.getBookTitle().equals(note.getBookTitle());
    }
}
