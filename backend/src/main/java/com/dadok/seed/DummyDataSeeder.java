package com.dadok.seed;

import com.dadok.dto.BookCreateRequestDTO;
import com.dadok.dto.BookSearchResponseDTO;
import com.dadok.entity.*;
import com.dadok.repository.*;
import com.dadok.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;

/**
 * 개발용 더미 데이터 넣기
 *
 * - application.properties 에 dadok.seed.enabled=true 일 때만 동작한다. (다 넣었으면 false 로 바꾸거나 지우기)
 * - 서버가 켜질 때 한 번 실행된다. (ApplicationRunner)
 * - 이미 더미 회원이 있으면 아무것도 하지 않는다 → 여러 번 재시작해도 중복으로 쌓이지 않음
 * - 책 정보(ISBN, 표지)는 카카오 책 검색 API 로 진짜 책을 찾아서 쓴다
 * - 더미 회원은 kakaoId 를 음수로 만들어서 진짜 카카오 회원과 겹치지 않게 했다
 *
 * 지우고 싶으면 DB 에서: 더미 회원(kakao_id < 0)의 review, reading_note, finished_book, shelf_book,
 * wish_book, reading_goal 을 지운 뒤 users 에서 kakao_id < 0 인 회원을 지우면 된다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "dadok.seed.enabled", havingValue = "true")
public class DummyDataSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final BookService bookService;
    private final ReviewRepository reviewRepository;
    private final ReadingNoteRepository readingNoteRepository;
    private final FinishedBookRepository finishedBookRepository;
    private final ShelfBookRepository shelfBookRepository;
    private final WishBookRepository wishBookRepository;
    private final ReadingGoalRepository readingGoalRepository;
    private final NoteLikeRepository noteLikeRepository;

    private static final String[] NICKNAMES = {
            "책먹는하마", "새벽독서", "밑줄긋는사람", "페이지터너", "느린독자", "문장수집가", "북카페단골", "오늘도한권"
    };

    // 카카오에서 검색할 책 (제목 + 저자로 검색하면 정확도가 올라간다)
    private static final String[] BOOK_QUERIES = {
            "소년이 온다 한강", "채식주의자 한강", "작별하지 않는다 한강", "아몬드 손원평", "불편한 편의점 김호연",
            "달러구트 꿈 백화점", "미드나잇 라이브러리", "데미안 헤르만 헤세", "어린 왕자 생텍쥐페리", "사피엔스 유발 하라리",
            "코스모스 칼 세이건", "지구 끝의 온실 김초엽", "파친코 이민진", "하얼빈 김훈", "아주 작은 습관의 힘",
            "1984 조지 오웰", "노르웨이의 숲 무라카미", "총 균 쇠", "나는 나로 살기로 했다", "트렌드 코리아"
    };

    private static final String[] ONE_LINERS = {
            "마지막 장을 덮고 한참을 멍하니 앉아 있었다",
            "문장 하나하나가 오래 마음에 남는 책",
            "왜 이제야 읽었을까 싶은 책",
            "출퇴근길에 읽다가 내릴 역을 지나쳤다",
            "생각보다 훨씬 따뜻한 이야기",
            "읽는 내내 숨을 고르게 되는 책",
            "두 번 읽으면 또 다른 게 보인다",
            "밑줄 긋다가 책이 형광펜으로 가득 찼다",
            "기대가 컸는데 그 이상이었다",
            "조금 어렵지만 끝까지 읽을 가치가 있다",
            "친구에게 꼭 선물하고 싶은 책",
            "잔잔하지만 묵직한 여운",
            "중반부터 손을 놓을 수가 없었다",
            "호불호는 있겠지만 나는 좋았다",
            "다 읽고 나니 세상이 조금 다르게 보인다",
            "지금의 나에게 꼭 필요한 책이었다"
    };

    private static final String[] REVIEW_BODIES = {
            "처음 몇 장은 낯설었는데, 인물들의 사정을 알게 되면서 점점 빠져들었다. 특히 후반부의 장면은 오래 기억에 남을 것 같다.",
            "짧은 문장들이 쌓여서 큰 울림을 만든다. 천천히 읽기를 추천한다.",
            "주말에 카페에서 한 번에 다 읽었다. 무겁지 않게 읽히는데 생각할 거리는 많다.",
            "작가가 던지는 질문에 계속 스스로 답해 보게 된다. 독서 모임 책으로도 좋을 것 같다.",
            "기대 없이 펼쳤다가 크게 감동받았다. 등장인물 모두에게 정이 간다.",
            null, null
    };

    private static final String[] NOTE_BODIES = {
            "오늘은 출근길에 30쪽 정도 읽었다. 주인공의 선택이 이해되면서도 마음이 아프다.",
            "“우리는 모두 각자의 속도로 자란다.” 이 문장이 오래 남는다.",
            "잠들기 전에 조금씩 읽는 중. 장면 묘사가 영화처럼 그려진다.",
            "중반부에 들어서니 이야기가 빠르게 흘러간다. 내일 마저 읽어야지.",
            "친구가 추천해 준 책. 생각보다 술술 읽힌다.",
            "어려운 부분이 있어서 두 번 읽었다. 메모해 둔 개념들을 정리해 봐야겠다.",
            "오늘은 많이 못 읽었지만 마음에 드는 구절을 하나 찾았다.",
            "드디어 다 읽었다! 마지막 장면에서 눈물이 났다.",
            "비 오는 날 창가에서 읽기 딱 좋은 책.",
            "등장인물 관계도를 그려 가며 읽는 중. 점점 퍼즐이 맞춰진다."
    };

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.findByKakaoId(-1L).isPresent()) {
            log.info("[더미 데이터] 이미 들어가 있어서 건너뜁니다.");
            seedLikesIfEmpty(); // 공감 기능은 나중에 생겨서, 공감이 하나도 없으면 공감만 따로 넣는다
            return;
        }
        log.info("[더미 데이터] 넣기 시작");
        Random random = new Random(42); // 시드를 고정하면 매번 같은 데이터가 만들어진다

        // 1. 회원
        List<User> users = new ArrayList<>();
        for (int i = 0; i < NICKNAMES.length; i++) {
            users.add(userRepository.save(new User(-(i + 1L), NICKNAMES[i])));
        }

        // 2. 책 (카카오 검색 첫 번째 결과)
        List<Book> books = new ArrayList<>();
        for (String query : BOOK_QUERIES) {
            try {
                Optional<BookSearchResponseDTO> found = bookService.searchBooks(query).stream()
                        .filter(b -> b.isbn() != null && !b.isbn().isBlank() && b.publisher() != null)
                        .findFirst();
                if (found.isEmpty()) continue;
                BookSearchResponseDTO b = found.get();
                Book book = bookService.registerBook(new BookCreateRequestDTO(
                        b.title(), b.author() == null ? "" : b.author(), b.isbn(), b.publisher(),
                        b.publishedDate(), b.description(), b.thumbnailUrl()));
                // 다른 검색어로 같은 책이 나올 수 있으니 중복은 빼기
                if (books.stream().noneMatch(x -> x.getId().equals(book.getId()))) {
                    books.add(book);
                }
            } catch (Exception e) {
                log.warn("[더미 데이터] '{}' 검색 실패: {}", query, e.getMessage());
            }
        }
        if (books.isEmpty()) {
            log.warn("[더미 데이터] 책을 하나도 못 가져왔어요. 카카오 API 키를 확인하세요.");
            return;
        }

        int year = LocalDate.now().getYear();
        LocalDate today = LocalDate.now();

        for (User user : users) {
            // 이 회원이 읽은 책 5~9권 (겹치지 않게 섞어서 앞에서부터)
            List<Book> myBooks = new ArrayList<>(books);
            Collections.shuffle(myBooks, random);
            myBooks = myBooks.subList(0, Math.min(myBooks.size(), 5 + random.nextInt(5)));

            for (int b = 0; b < myBooks.size(); b++) {
                Book book = myBooks.get(b);
                shelfBookRepository.save(new ShelfBook(user, book, book.getTitle()));

                // 리뷰 (대부분 남기고, 별점은 3~5점 위주)
                if (random.nextInt(10) < 8) {
                    int rating = 5 + random.nextInt(6); // 5~10 (= 2.5~5점)
                    reviewRepository.save(new Review(
                            book, user,
                            ONE_LINERS[random.nextInt(ONE_LINERS.length)],
                            rating,
                            REVIEW_BODIES[random.nextInt(REVIEW_BODIES.length)],
                            random.nextInt(10) == 0));
                }

                // 독서노트 2~5개: 올해 안의 날짜로 흩어서
                int noteCount = 2 + random.nextInt(4);
                LocalDate start = today.minusDays(20 + random.nextInt(300));
                if (start.getYear() < year) start = LocalDate.of(year, 1, 1).plusDays(random.nextInt(20));
                boolean willFinish = random.nextInt(10) < 6;
                int page = 0;
                for (int n = 0; n < noteCount; n++) {
                    LocalDate date = start.plusDays(n * (1 + random.nextInt(4)));
                    if (date.isAfter(today)) date = today;
                    page += 30 + random.nextInt(60);
                    boolean last = n == noteCount - 1;
                    boolean finished = willFinish && last;
                    readingNoteRepository.save(new ReadingNote(
                            user, book, book.getTitle(), date, page, finished,
                            random.nextInt(10) < 7, // 70% 는 공개
                            finished ? NOTE_BODIES[7] : NOTE_BODIES[random.nextInt(NOTE_BODIES.length)]));
                    if (finished) {
                        finishedBookRepository.save(new FinishedBook(user, book.getIsbn(), book.getTitle(), date));
                    }
                }
            }

            // 읽고 싶은 책 1~3권 (아직 안 읽은 책 중에서)
            List<Book> others = new ArrayList<>(books);
            others.removeAll(myBooks);
            Collections.shuffle(others, random);
            others.stream().limit(1 + random.nextInt(3))
                    .forEach(book -> wishBookRepository.save(new WishBook(user, book)));

            // 연간 목표
            readingGoalRepository.save(new ReadingGoal(user, year, 12 + random.nextInt(4) * 6));
        }

        seedLikesIfEmpty();
        log.info("[더미 데이터] 완료: 회원 {}명, 책 {}권", users.size(), books.size());
    }

    // 더미 회원들이 다른 사람의 공개 노트에 공감을 누른다 (공감이 하나도 없을 때만)
    private void seedLikesIfEmpty() {
        if (noteLikeRepository.count() > 0) return;
        Random random = new Random(7);
        List<ReadingNote> publicNotes = readingNoteRepository.findTop200ByPublicNoteTrueOrderByCreatedAtDesc();
        int count = 0;
        for (int i = 1; i <= NICKNAMES.length; i++) {
            Optional<User> found = userRepository.findByKakaoId((long) -i);
            if (found.isEmpty()) continue;
            User user = found.get();
            for (ReadingNote note : publicNotes) {
                boolean mine = note.getUser().getId().equals(user.getId());
                if (!mine && random.nextInt(100) < 30) { // 30% 확률로 공감
                    noteLikeRepository.save(new NoteLike(user, note));
                    count++;
                }
            }
        }
        log.info("[더미 데이터] 공감 {}개 추가", count);
    }
}
