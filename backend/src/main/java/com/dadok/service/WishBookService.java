package com.dadok.service;

import com.dadok.dto.BookCreateRequestDTO;
import com.dadok.entity.Book;
import com.dadok.entity.User;
import com.dadok.entity.WishBook;
import com.dadok.repository.UserRepository;
import com.dadok.repository.WishBookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class WishBookService {

    private final WishBookRepository wishBookRepository;
    private final UserRepository userRepository;
    private final BookService bookService;

    public List<WishBook> findMyWishes(Long userId) {
        return wishBookRepository.findAllByUserIdOrderByCreatedAtDesc(userId);
    }

    // 읽고 싶은 책에 담기. 이미 담겨 있으면 그대로 돌려준다
    @Transactional
    public WishBook addWish(Long userId, BookCreateRequestDTO bookDto) {
        if (bookDto == null || bookDto.isbn() == null || bookDto.isbn().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "책 정보가 필요해요.");
        }
        Book book = bookService.registerBook(bookDto);
        return wishBookRepository.findByUserIdAndBookId(userId, book.getId())
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
                    return wishBookRepository.save(new WishBook(user, book));
                });
    }

    @Transactional
    public void removeWish(Long userId, Long id) {
        WishBook wishBook = wishBookRepository.findById(id)
                .filter(w -> w.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        wishBookRepository.delete(wishBook);
    }
}
