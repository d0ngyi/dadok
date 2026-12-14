package com.dadok.seed;

import com.dadok.community.Follow;
import com.dadok.community.FollowRepository;
import com.dadok.community.NoteComment;
import com.dadok.community.NoteCommentRepository;
import com.dadok.dto.BookSearchResponseDTO;
import com.dadok.entity.*;
import com.dadok.repository.*;
import com.dadok.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;

/**
 * 체험용 데이터: 모든 화면을 직접 눌러 보며 확인할 수 있게 채워 준다.
 *
 * - 켜는 법: 서버를 켤 때 dadok.demo.enabled=true
 *     ./gradlew bootRun --args='--dadok.demo.enabled=true'
 * - 로그인: 이메일 demo@dadok.com / 비밀번호 demo1234
 * - 한 번만 들어간다. (체험 계정이 이미 있으면 건너뛴다)
 *   다시 넣고 싶으면 설정 화면에서 체험 계정을 탈퇴한 뒤 서버를 다시 켜면 된다.
 *
 * 들어가는 것
 * - 체험 계정: 읽는 중 3권 / 완독 4권 / 읽고 싶은 책 3권, 올해 독서노트(연속 기록 6일 포함),
 *   리뷰, 모은 문장, 연간 목표
 * - 다른 독자들: 최근 10일 동안의 공개 기록과 공감 (둘러보기의 오늘·어제, 인기 책, 이번 주 완독이 채워진다)
 * - 커뮤니티: 댓글, 팔로우 (체험 계정이 이미 있어도 댓글이 하나도 없으면 이것만 채운다)
 *
 * 마이그레이션(UserTableMigration 등)이 끝난 뒤에 돌도록 ApplicationReadyEvent + 늦은 순서로 실행한다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "dadok.demo.enabled", havingValue = "true")
public class DemoDataSeeder {

    public static final String DEMO_EMAIL = "demo@dadok.com";
    private static final String DEMO_PASSWORD = "demo1234";

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final BookService bookService;
    private final ShelfBookRepository shelfBookRepository;
    private final ReadingNoteRepository readingNoteRepository;
    private final ReviewRepository reviewRepository;
    private final QuoteRepository quoteRepository;
    private final ReadingGoalRepository readingGoalRepository;
    private final NoteLikeRepository noteLikeRepository;
    private final NoteCommentRepository commentRepository;
    private final FollowRepository followRepository;
    private final PasswordEncoder passwordEncoder;

    // 다른 독자들 (기존 더미 데이터와 같은 회원을 쓴다: 카카오 id -1 ~ -8)
    private static final String[] NICKNAMES = {
            "책먹는하마", "새벽독서", "밑줄긋는사람", "페이지터너", "느린독자", "문장수집가", "북카페단골", "오늘도한권"
    };

    // 책이 부족할 때 카카오에서 찾아 올 책. 카카오 검색이 안 되면 표지 없이 제목·저자만으로 만든다.
    private static final String[][] BOOKS = {
            {"소년이 온다", "한강", "창비"}, {"채식주의자", "한강", "창비"}, {"작별하지 않는다", "한강", "문학동네"},
            {"아몬드", "손원평", "창비"}, {"불편한 편의점", "김호연", "나무옆의자"}, {"달러구트 꿈 백화점", "이미예", "팩토리나인"},
            {"미드나잇 라이브러리", "매트 헤이그", "인플루엔셜"}, {"데미안", "헤르만 헤세", "민음사"},
            {"어린 왕자", "생텍쥐페리", "열린책들"}, {"사피엔스", "유발 하라리", "김영사"}, {"코스모스", "칼 세이건", "사이언스북스"},
            {"지구 끝의 온실", "김초엽", "자이언트북스"}, {"파친코", "이민진", "인플루엔셜"}, {"아주 작은 습관의 힘", "제임스 클리어", "비즈니스북스"}
    };

    private static final String[] SHORT_NOTES = {
            "출근길 지하철에서 30쪽. 내릴 역을 지나칠 뻔했다.",
            "오늘은 많이 못 읽었지만 마음에 드는 구절을 하나 찾았다.",
            "잠들기 전에 조금씩. 장면 묘사가 영화처럼 그려진다.",
            "중반부에 들어서니 이야기가 빠르게 흘러간다. 내일 마저 읽어야지.",
            "이번 주 독서 모임 책. 이야기하고 싶은 질문을 정리해 뒀다.",
            "비 오는 날 창가에서 읽기 딱 좋은 책."
    };
    private static final String[] LONG_NOTES = {
            "처음 몇 장은 낯설었는데, 인물들의 사정을 알게 되면서 점점 빠져들었다. 특히 두 사람이 다시 만나는 장면에서는 한참 책을 덮고 창밖을 봤다. 문장이 짧은데 그 사이의 여백이 길다.",
            "작가가 던지는 질문에 계속 스스로 답해 보게 된다. 나라면 어땠을까. 쉽게 답할 수 없는 질문들이라 오히려 좋았다. 독서 모임에서 이야기 나누기 좋은 책.",
            "주말에 카페에서 두 시간 동안 100쪽을 읽었다. 무겁지 않게 읽히는데 생각할 거리는 많다. 메모해 둔 문장들을 정리해 봐야겠다.",
            "어려운 부분이 있어서 두 번 읽었다. 그래도 끝까지 붙잡고 있으니 앞에서 흩어져 있던 이야기들이 하나로 이어지는 순간이 왔다. 이 맛에 책을 읽는다."
    };
    private static final String FINISH_NOTE = "드디어 다 읽었다! 마지막 장을 덮고 한참을 멍하니 앉아 있었다.";

    private static final String[] ONE_LINERS = {
            "마지막 장을 덮고 한참을 멍하니 앉아 있었다", "문장 하나하나가 오래 마음에 남는 책",
            "왜 이제야 읽었을까 싶은 책", "생각보다 훨씬 따뜻한 이야기", "두 번 읽으면 또 다른 게 보인다"
    };
    private static final String[] COMMENTS = {
            "저도 이 부분에서 한참 멈춰 있었어요.",
            "이 문장 덕분에 다시 읽고 싶어졌어요 📖",
            "완독 축하드려요! 🎉",
            "어떤 마음으로 읽으셨는지 전해져요.",
            "저는 오히려 반대로 느꼈는데, 이렇게 보니 또 새롭네요.",
            "다음 책도 기대할게요!",
            "읽고 싶은 책에 담아 갑니다.",
            "출퇴근길에 조금씩 읽고 있는데 저도 비슷한 생각이 들었어요."
    };

    private static final String[] QUOTES = {
            "우리는 모두 각자의 속도로 자란다.",
            "새는 알에서 나오려고 투쟁한다. 알은 세계이다.",
            "가장 중요한 것은 눈에 보이지 않아.",
            "오늘 하루를 잘 보내는 것, 그게 인생을 잘 사는 방법이다.",
            "습관은 자기 계발의 복리다.",
            "당신이 후회하는 모든 일이 당신을 여기까지 데려왔다.",
            "기억한다는 것은 다시 살아낸다는 것이다.",
            "아무것도 하지 않으면 아무 일도 일어나지 않는다."
    };

    @Order(100)
    @EventListener(ApplicationReadyEvent.class)
    public void seed() {
        Optional<User> existing = userRepository.findByEmail(DEMO_EMAIL);
        if (existing.isPresent()) {
            if (!existing.get().isEmailVerified()) {
                existing.get().verifyEmail(); // 체험 계정에는 인증 안내 띠를 띄우지 않아요
                userRepository.save(existing.get());
            }
            if (commentRepository.count() == 0) {
                seedCommunity(existing.get(), prepareReaders(), new Random(7));
            }
            log.info("[체험 데이터] 체험 계정이 이미 있어서 건너뜁니다. (로그인: {} / {})", DEMO_EMAIL, DEMO_PASSWORD);
            return;
        }
        log.info("[체험 데이터] 넣기 시작");
        Random random = new Random(2026);
        LocalDate today = LocalDate.now();

        List<Book> books = prepareBooks();
        if (books.size() < 10) {
            log.warn("[체험 데이터] 책이 {}권뿐이라 건너뜁니다.", books.size());
            return;
        }
        List<User> readers = prepareReaders();

        // ===== 1. 체험 계정 =====
        User demoUser = User.ofEmail(DEMO_EMAIL, passwordEncoder.encode(DEMO_PASSWORD), "다독체험");
        demoUser.verifyEmail(); // 체험 계정은 인증된 것으로 둬요
        User demo = userRepository.save(demoUser);
        List<Book> mine = new ArrayList<>(books);
        Collections.shuffle(mine, random);
        List<Book> reading = mine.subList(0, 3);
        List<Book> finished = mine.subList(3, 7);
        List<Book> wishes = mine.subList(7, 10);

        // 완독한 책 4권: 올해 여러 달에 걸쳐 3번씩 기록하고 마지막에 완독 → 통계의 월별 그래프가 채워진다
        int[] finishMonths = {2, 5, 8, 11};
        for (int i = 0; i < finished.size(); i++) {
            Book book = finished.get(i);
            ShelfBook shelf = shelfBookRepository.save(new ShelfBook(demo, book, book.getTitle(), ShelfStatus.READING));
            LocalDate start = LocalDate.of(today.getYear(), Math.min(finishMonths[i], today.getMonthValue()), 3);
            int page = 0;
            for (int n = 0; n < 3; n++) {
                LocalDate date = start.plusDays(n * 6L);
                if (date.isAfter(today)) date = today.minusDays(10);
                page += 70 + random.nextInt(60);
                boolean last = n == 2;
                readingNoteRepository.save(new ReadingNote(demo, book, book.getTitle(), date, page, last, n != 1,
                        last ? FINISH_NOTE : LONG_NOTES[random.nextInt(LONG_NOTES.length)]));
                if (last) {
                    shelf.finish(date);
                    shelfBookRepository.save(shelf);
                }
            }
            // 완독한 책에는 리뷰도 남긴다
            reviewRepository.save(new Review(book, demo, ONE_LINERS[i % ONE_LINERS.length], 7 + random.nextInt(4),
                    LONG_NOTES[i % LONG_NOTES.length], i == 3));
        }

        // 읽는 중 3권: 오늘까지 6일 연속 기록 → 연속 기록 배지가 켜진다
        for (Book book : reading) {
            shelfBookRepository.save(new ShelfBook(demo, book, book.getTitle(), ShelfStatus.READING));
        }
        int[] pages = {20, 15, 10};
        for (int d = 5; d >= 0; d--) {
            int idx = d % 3;
            Book book = reading.get(idx);
            pages[idx] += 25 + random.nextInt(40);
            String content = d % 2 == 0 ? SHORT_NOTES[d % SHORT_NOTES.length] : LONG_NOTES[d % LONG_NOTES.length];
            readingNoteRepository.save(new ReadingNote(demo, book, book.getTitle(), today.minusDays(d), pages[idx], false, d < 4, content));
        }

        // 읽고 싶은 책 3권
        for (Book book : wishes) {
            shelfBookRepository.save(new ShelfBook(demo, book, book.getTitle(), ShelfStatus.WISH));
        }

        // 모은 문장 8개 (읽은 책들에서)
        List<Book> read = new ArrayList<>(finished);
        read.addAll(reading);
        for (int i = 0; i < QUOTES.length; i++) {
            Book book = read.get(i % read.size());
            quoteRepository.save(new Quote(demo, book, book.getTitle(), QUOTES[i], 20 + random.nextInt(250)));
        }

        readingGoalRepository.save(new ReadingGoal(demo, today.getYear(), 12));

        // ===== 2. 다른 독자들의 최근 공개 기록 (최근 10일) =====
        // 앞쪽 책 6권에 기록이 몰리게 해서 '요즘 많이 기록되는 책' 순위가 생기게 한다
        List<ReadingNote> fresh = new ArrayList<>();
        for (int i = 0; i < 48; i++) {
            User reader = readers.get(random.nextInt(readers.size()));
            Book book = books.get(random.nextInt(10) < 7 ? random.nextInt(6) : random.nextInt(books.size()));
            LocalDate date = today.minusDays(i < 10 ? 0 : i < 18 ? 1 : random.nextInt(10));
            boolean done = random.nextInt(10) == 0;
            String content = done ? FINISH_NOTE
                    : random.nextBoolean() ? SHORT_NOTES[random.nextInt(SHORT_NOTES.length)] : LONG_NOTES[random.nextInt(LONG_NOTES.length)];
            fresh.add(readingNoteRepository.save(new ReadingNote(reader, book, book.getTitle(), date,
                    done ? null : 30 + random.nextInt(300), done, true, content)));
            if (!reviewRepository.existsByUserIdAndBookId(reader.getId(), book.getId()) && random.nextInt(3) == 0) {
                reviewRepository.save(new Review(book, reader, ONE_LINERS[random.nextInt(ONE_LINERS.length)],
                        5 + random.nextInt(6), null, false));
            }
        }

        // 공감: 다른 독자들이 최근 기록과 체험 계정의 공개 기록에 공감한다
        List<ReadingNote> likeTargets = new ArrayList<>(fresh);
        likeTargets.addAll(readingNoteRepository.findAllByUserIdOrderByReadDateDescIdDesc(demo.getId()).stream()
                .filter(ReadingNote::isPublicNote).toList());
        int likes = 0;
        for (ReadingNote note : likeTargets) {
            for (User reader : readers) {
                if (!reader.getId().equals(note.getUser().getId()) && random.nextInt(100) < 35) {
                    noteLikeRepository.save(new NoteLike(reader, note));
                    likes++;
                }
            }
        }

        seedCommunity(demo, readers, random);
        log.info("[체험 데이터] 완료: 체험 계정 1명, 최근 공개 기록 {}개, 공감 {}개", fresh.size(), likes);
        log.info("[체험 데이터] 로그인 → 이메일 {} / 비밀번호 {}", DEMO_EMAIL, DEMO_PASSWORD);
    }

    // 댓글과 팔로우: 둘러보기의 댓글, 팔로잉 탭, 알림, 프로필의 팔로워 수가 채워진다
    private void seedCommunity(User demo, List<User> readers, Random random) {
        // 팔로우: 체험 계정 → 독자 4명, 독자 5명 → 체험 계정, 독자끼리 조금
        int follows = 0;
        for (int i = 0; i < readers.size(); i++) {
            User reader = readers.get(i);
            if (i < 4) follows += follow(demo, reader);
            if (i % 2 == 0 || i == 1) follows += follow(reader, demo);
            User other = readers.get((i + 1 + random.nextInt(readers.size() - 1)) % readers.size());
            if (!other.getId().equals(reader.getId())) follows += follow(reader, other);
        }

        // 댓글: 최근 공개 기록의 절반 정도에 1~3개, 체험 계정의 공개 기록에는 꼭 하나씩 (알림 확인용)
        int comments = 0;
        for (ReadingNote note : readingNoteRepository.findTop200ByPublicNoteTrueAndHiddenFalseOrderByCreatedAtDesc()) {
            boolean mine = note.getUser().getId().equals(demo.getId());
            if (!mine && random.nextInt(100) >= 45) continue;
            int n = mine ? 1 + random.nextInt(2) : 1 + random.nextInt(3);
            for (int k = 0; k < n; k++) {
                User writer = readers.get(random.nextInt(readers.size()));
                if (writer.getId().equals(note.getUser().getId())) continue;
                // 완독 축하(2번)는 완독 기록에만
                int pick = random.nextInt(COMMENTS.length - 1);
                String text = note.isFinished() && k == 0 ? COMMENTS[2] : COMMENTS[pick >= 2 ? pick + 1 : pick];
                commentRepository.save(new NoteComment(note, writer, text));
                comments++;
            }
        }
        log.info("[체험 데이터] 커뮤니티: 팔로우 {}개, 댓글 {}개", follows, comments);
    }

    private int follow(User follower, User followee) {
        if (follower.getId().equals(followee.getId())
                || followRepository.existsByFollowerIdAndFolloweeId(follower.getId(), followee.getId())) return 0;
        followRepository.save(new Follow(follower, followee));
        return 1;
    }

    // DB에 있는 책을 쓰고, 모자라면 카카오에서 찾아 등록한다 (안 되면 표지 없이 만든다)
    private List<Book> prepareBooks() {
        List<Book> books = new ArrayList<>(bookRepository.findAll());
        for (int i = 0; i < BOOKS.length && books.size() < 14; i++) {
            String[] b = BOOKS[i];
            if (books.stream().anyMatch(x -> x.getTitle().equals(b[0]))) continue;
            Book book = null;
            try {
                Optional<BookSearchResponseDTO> found = bookService.searchBooks(b[0] + " " + b[1]).stream()
                        .filter(r -> r.isbn() != null && !r.isbn().isBlank() && r.publisher() != null)
                        .findFirst();
                if (found.isPresent()) {
                    BookSearchResponseDTO r = found.get();
                    book = bookService.registerBook(r.title(), r.author() == null ? "" : r.author(), r.isbn(), r.publisher(),
                            r.publishedDate(), r.description(), r.thumbnailUrl());
                }
            } catch (Exception e) {
                log.warn("[체험 데이터] '{}' 카카오 검색 실패 → 표지 없이 만듭니다: {}", b[0], e.getMessage());
            }
            if (book == null) {
                String isbn = "DEMO" + String.format("%09d", i);
                book = bookRepository.findByIsbn(isbn)
                        .orElseGet(() -> bookRepository.save(new Book(b[0], b[1], isbn, b[2], null, null, null)));
            }
            Book saved = book;
            if (books.stream().noneMatch(x -> x.getId().equals(saved.getId()))) books.add(saved);
        }
        return books;
    }

    // 다른 독자들: 기존 더미 회원이 있으면 쓰고, 없으면 만든다
    private List<User> prepareReaders() {
        List<User> readers = new ArrayList<>();
        for (int i = 0; i < NICKNAMES.length; i++) {
            long kakaoId = -(i + 1L);
            String nickname = NICKNAMES[i];
            readers.add(userRepository.findByKakaoId(kakaoId).orElseGet(() -> userRepository.save(new User(kakaoId, nickname))));
        }
        return readers;
    }
}
