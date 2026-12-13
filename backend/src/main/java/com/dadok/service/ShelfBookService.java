package com.dadok.service;

import com.dadok.dto.ShelfBookRequestDTO;
import com.dadok.entity.Book;
import com.dadok.entity.ShelfBook;
import com.dadok.entity.User;
import com.dadok.repository.ShelfBookRepository;
import com.dadok.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ShelfBookService {

    private final ShelfBookRepository shelfBookRepository;
    private final UserRepository userRepository;
    private final BookService bookService;

    public List<ShelfBook> findMyShelf(Long userId) {
        return shelfBookRepository.findAllByUserIdOrderByCreatedAtDesc(userId);
    }

    // 책장에 추가. 이미 꽂혀 있으면 그대로 돌려준다 (중복 방지)
    @Transactional
    public ShelfBook addBook(Long userId, ShelfBookRequestDTO dto) {
        Book book = null;
        String title = dto.bookTitle();
        if (dto.book() != null && dto.book().isbn() != null && !dto.book().isbn().isBlank()) {
            book = bookService.registerBook(dto.book());
            title = book.getTitle();
        }
        if (title == null || title.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "책 이름이 필요해요.");
        }
        String cleanTitle = title.trim();

        Optional<ShelfBook> existing = book != null
                ? shelfBookRepository.findByUserIdAndBookId(userId, book.getId())
                : shelfBookRepository.findByUserIdAndBookIsNullAndBookTitle(userId, cleanTitle);
        if (existing.isPresent()) {
            return existing.get();
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return shelfBookRepository.save(new ShelfBook(user, book, cleanTitle));
    }

    @Transactional
    public void removeBook(Long userId, Long id) {
        ShelfBook shelfBook = shelfBookRepository.findById(id)
                .filter(s -> s.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        shelfBookRepository.delete(shelfBook);
    }
}
