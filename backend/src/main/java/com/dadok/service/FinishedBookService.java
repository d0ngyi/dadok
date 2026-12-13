package com.dadok.service;

import com.dadok.entity.FinishedBook;
import com.dadok.entity.User;
import com.dadok.repository.FinishedBookRepository;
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
        finishedBookRepository.delete(finishedBook);
    }
}
