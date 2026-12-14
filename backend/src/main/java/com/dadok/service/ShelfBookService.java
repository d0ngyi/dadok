package com.dadok.service;

import com.dadok.dto.BookCreateRequestDTO;
import com.dadok.dto.ShelfBookRequestDTO;
import com.dadok.entity.*;
import com.dadok.repository.BookRepository;
import com.dadok.repository.ReadingNoteRepository;
import com.dadok.repository.ShelfBookRepository;
import com.dadok.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * "내 책"의 모든 상태 변화를 여기 한 곳에서 처리한다.
 *   읽고 싶음(WISH) → 읽는 중(READING) → 완독(FINISHED)
 * 책장, 읽고 싶은 책, 완독 API 는 모두 이 서비스를 부른다.
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ShelfBookService {

    private final ShelfBookRepository shelfBookRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final BookService bookService;
    private final ReadingNoteRepository readingNoteRepository;

    // ===== 조회 =====

    // 책장: 읽는 중 + 완독 (읽고 싶은 책은 따로)
    public List<ShelfBook> findMyShelf(Long userId) {
        return shelfBookRepository.findAllByUserIdOrderByCreatedAtDesc(userId).stream()
                .filter(s -> s.getStatus() != ShelfStatus.WISH)
                .toList();
    }

    public List<ShelfBook> findMyWishes(Long userId) {
        return shelfBookRepository.findAllByUserIdOrderByCreatedAtDesc(userId).stream()
                .filter(s -> s.getStatus() == ShelfStatus.WISH && s.getBook() != null)
                .toList();
    }

    public List<ShelfBook> findMyFinished(Long userId) {
        return shelfBookRepository.findAllByUserIdAndStatusOrderByFinishedDateDesc(userId, ShelfStatus.FINISHED);
    }

    // ===== 상태 바꾸기 =====

    // 책장에 꽂기 = 읽는 중. 읽고 싶은 책이었으면 읽는 중으로 바뀌고, 이미 완독이면 그대로
    @Transactional
    public ShelfBook addBook(Long userId, ShelfBookRequestDTO dto) {
        ShelfBook shelf = findOrCreate(userId, registerIfSearched(dto.book()), dto.bookTitle(), ShelfStatus.READING);
        if (shelf.getStatus() == ShelfStatus.WISH) shelf.startReading();
        return shelf;
    }

    // 독서노트를 쓰면 자동으로 책장에 (읽고 싶은 책이었으면 읽는 중으로)
    @Transactional
    public ShelfBook ensureReading(Long userId, Book book, String title) {
        ShelfBook shelf = findOrCreate(userId, book, title, ShelfStatus.READING);
        if (shelf.getStatus() == ShelfStatus.WISH) shelf.startReading();
        return shelf;
    }

    // 읽고 싶은 책에 담기. 이미 읽는 중이거나 완독한 책이면 그대로 둔다
    @Transactional
    public ShelfBook addWish(Long userId, BookCreateRequestDTO bookDto) {
        if (bookDto == null || isBlank(bookDto.isbn())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "책 정보가 필요해요.");
        }
        Book book = bookService.registerBook(bookDto);
        return findOrCreate(userId, book, book.getTitle(), ShelfStatus.WISH);
    }

    // 읽고 싶은 책에서 빼기 (읽고 싶음 상태일 때만 지운다)
    @Transactional
    public void removeWish(Long userId, Long id) {
        ShelfBook shelf = findMine(userId, id);
        if (shelf.getStatus() != ShelfStatus.WISH) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 읽기 시작한 책이라 읽고 싶은 책 목록에 없어요.");
        }
        shelfBookRepository.delete(shelf);
    }

    // 완독 처리. 책장에 없으면 만들고, 이미 완독이면 날짜만 바꾼다
    @Transactional
    public ShelfBook markFinished(Long userId, String isbn, String bookTitle, LocalDate finishedDate) {
        Book book = isBlank(isbn) ? null : bookRepository.findByIsbn(isbn).orElse(null);
        ShelfBook shelf = findOrCreate(userId, book, bookTitle, ShelfStatus.FINISHED);
        shelf.finish(finishedDate != null ? finishedDate : LocalDate.now());
        return shelf;
    }

    // 완독 취소 → 읽는 중으로. 그 책 노트의 "완독" 표시도 같이 내려서 어긋나지 않게 한다
    @Transactional
    public void cancelFinished(Long userId, Long id) {
        ShelfBook shelf = findMine(userId, id);
        shelf.startReading();
        readingNoteRepository.findAllByUserIdOrderByReadDateDescIdDesc(userId).stream()
                .filter(n -> n.isFinished() && isSameBook(n, shelf))
                .forEach(ReadingNote::unmarkFinished);
    }

    // 책장에서 빼기 (상태와 상관없이 지운다. 기록은 남는다)
    @Transactional
    public void removeBook(Long userId, Long id) {
        shelfBookRepository.delete(findMine(userId, id));
    }

    // ===== 내부 도우미 =====

    // 같은 책 = 검색한 책이면 ISBN, 직접 적은 책이면 이름. 없으면 새로 만든다 (회원 + 책 하나당 한 줄 유지)
    private ShelfBook findOrCreate(Long userId, Book book, String rawTitle, ShelfStatus statusIfNew) {
        String title = book != null ? book.getTitle() : rawTitle == null ? "" : rawTitle.trim();
        if (title.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "책 이름이 필요해요.");
        }
        Optional<ShelfBook> existing = book != null
                ? shelfBookRepository.findByUserIdAndBookIsbn(userId, book.getIsbn())
                : shelfBookRepository.findByUserIdAndBookIsNullAndBookTitle(userId, title);
        if (existing.isPresent()) return existing.get();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return shelfBookRepository.save(new ShelfBook(user, book, title, statusIfNew));
    }

    private Book registerIfSearched(BookCreateRequestDTO dto) {
        return dto != null && !isBlank(dto.isbn()) ? bookService.registerBook(dto) : null;
    }

    private ShelfBook findMine(Long userId, Long id) {
        return shelfBookRepository.findById(id)
                .filter(s -> s.getUser().getId().equals(userId)) // 남의 책은 없는 것처럼 404
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private boolean isSameBook(ReadingNote note, ShelfBook shelf) {
        if (shelf.getBook() != null) {
            return note.getBook() != null && shelf.getBook().getIsbn().equals(note.getBook().getIsbn());
        }
        return note.getBook() == null && shelf.getBookTitle().equals(note.getBookTitle());
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
