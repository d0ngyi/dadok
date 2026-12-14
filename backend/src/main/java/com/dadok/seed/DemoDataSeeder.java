package com.dadok.seed;

import com.dadok.community.Follow;
import com.dadok.community.FollowRepository;
import com.dadok.community.NoteComment;
import com.dadok.community.NoteCommentRepository;
import com.dadok.auth.AccountService;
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
import org.springframework.jdbc.core.JdbcTemplate;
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
    private final AccountService accountService;
    private final JdbcTemplate jdbc;

    // 체험 데이터 모양이 바뀌면 숫자를 올린다. DB 에 남은 버전이 더 낮으면 예시 데이터를 지우고 새로 넣는다.
    // 2: 책 48권, 독자 기록은 책이 겹치지 않게
    // 3: 모은 문장을 실제 그 책에 연결
    private static final int SEED_VERSION = 3;

    // 다른 독자들 (카카오 id -1 ~ -12, 진짜 카카오 회원과 겹치지 않게 음수)
    private static final String[] NICKNAMES = {
            "책먹는하마", "새벽독서", "밑줄긋는사람", "페이지터너", "느린독자", "문장수집가", "북카페단골", "오늘도한권",
            "주말독서가", "한줄평장인", "책갈피수집", "도서관옆집"
    };

    // 예시 데이터에 쓰는 책 48권 (한국 소설, 외국 소설, 시, 과학, 인문, 경제, 자기계발, 에세이를 고루).
    // 체험 계정이 10권을 쓰고, 나머지 38권은 독자 기록에 한 권씩만 쓴다 → 둘러보기에서 책이 겹치지 않는다.
    // 카카오에서 찾아 표지까지 가져오고, 검색이 안 되면 표지 없이 제목·저자만으로 만든다.
    private static final String[][] BOOKS = {
            // 한국 소설
            {"소년이 온다", "한강", "창비"}, {"아몬드", "손원평", "창비"}, {"불편한 편의점", "김호연", "나무옆의자"},
            {"달러구트 꿈 백화점", "이미예", "팩토리나인"}, {"지구 끝의 온실", "김초엽", "자이언트북스"},
            {"82년생 김지영", "조남주", "민음사"}, {"7년의 밤", "정유정", "은행나무"}, {"시선으로부터", "정세랑", "문학동네"},
            {"어서 오세요, 휴남동 서점입니다", "황보름", "클레이하우스"}, {"메리골드 마음 세탁소", "윤정은", "북로망스"},
            {"난장이가 쏘아올린 작은 공", "조세희", "이성과힘"}, {"토지", "박경리", "다산책방"},
            // 외국 소설
            {"파친코", "이민진", "인플루엔셜"}, {"미드나잇 라이브러리", "매트 헤이그", "인플루엔셜"},
            {"데미안", "헤르만 헤세", "민음사"}, {"어린 왕자", "생텍쥐페리", "열린책들"}, {"1984", "조지 오웰", "민음사"},
            {"위대한 개츠비", "스콧 피츠제럴드", "민음사"}, {"이방인", "알베르 카뮈", "민음사"},
            {"노르웨이의 숲", "무라카미 하루키", "민음사"}, {"나미야 잡화점의 기적", "히가시노 게이고", "현대문학"},
            {"프로젝트 헤일메리", "앤디 위어", "알에이치코리아"}, {"백년의 고독", "가브리엘 가르시아 마르케스", "민음사"},
            {"클라라와 태양", "가즈오 이시구로", "민음사"}, {"연금술사", "파울로 코엘료", "문학동네"},
            {"모모", "미하엘 엔데", "비룡소"}, {"해리 포터와 마법사의 돌", "J.K. 롤링", "문학수첩"},
            // 시
            {"입 속의 검은 잎", "기형도", "문학과지성사"}, {"하늘과 바람과 별과 시", "윤동주", "더스토리"},
            // 과학 · 인문
            {"사피엔스", "유발 하라리", "김영사"}, {"코스모스", "칼 세이건", "사이언스북스"},
            {"이기적 유전자", "리처드 도킨스", "을유문화사"}, {"총 균 쇠", "재레드 다이아몬드", "김영사"},
            {"정의란 무엇인가", "마이클 샌델", "와이즈베리"}, {"물고기는 존재하지 않는다", "룰루 밀러", "곰출판"},
            {"떨림과 울림", "김상욱", "동아시아"}, {"지적 대화를 위한 넓고 얕은 지식", "채사장", "웨일북"},
            {"도둑맞은 집중력", "요한 하리", "어크로스"},
            // 경제 · 자기계발
            {"아주 작은 습관의 힘", "제임스 클리어", "비즈니스북스"}, {"돈의 심리학", "모건 하우절", "인플루엔셜"},
            {"원씽", "게리 켈러", "비즈니스북스"}, {"세이노의 가르침", "세이노", "데이원"},
            // 에세이
            {"죽고 싶지만 떡볶이는 먹고 싶어", "백세희", "흔"}, {"언어의 온도", "이기주", "말글터"},
            {"여행의 이유", "김영하", "문학동네"}, {"나는 나로 살기로 했다", "김수현", "마음의숲"},
            {"아무튼, 술", "김혼비", "제철소"}, {"보통의 언어들", "김이나", "위즈덤하우스"}
    };

    private static final String[] SHORT_NOTES = {
            "출근길 지하철에서 30쪽. 내릴 역을 지나칠 뻔했다.",
            "오늘은 많이 못 읽었지만 마음에 드는 구절을 하나 찾았다.",
            "잠들기 전에 조금씩. 장면이 영화처럼 그려진다.",
            "중반부에 들어서니 이야기가 빠르게 흘러간다. 내일 마저 읽어야지.",
            "이번 주 독서 모임 책. 이야기하고 싶은 질문을 정리해 뒀다.",
            "비 오는 날 창가에서 읽기 딱 좋은 책.",
            "점심시간에 회사 앞 벤치에서 한 챕터. 바람이 좋았다.",
            "표시해 둔 포스트잇이 벌써 열 장이 넘었다.",
            "생각보다 술술 읽힌다. 주말이면 끝낼 수 있을 것 같다.",
            "한 문단을 세 번 읽었다. 천천히 읽어야 하는 책.",
            "친구가 추천해 줘서 시작했는데 왜 추천했는지 알겠다.",
            "도서관에서 빌렸는데 결국 사서 다시 읽을 것 같다."
    };
    private static final String[] LONG_NOTES = {
            "처음 몇 장은 낯설었는데, 인물들의 사정을 알게 되면서 점점 빠져들었다. 한참 책을 덮고 창밖을 봤다. 문장이 짧은데 그 사이의 여백이 길다.",
            "작가가 던지는 질문에 계속 스스로 답해 보게 된다. 나라면 어땠을까. 쉽게 답할 수 없는 질문들이라 오히려 좋았다.",
            "주말에 카페에서 두 시간 동안 100쪽을 읽었다. 무겁지 않게 읽히는데 생각할 거리는 많다. 메모해 둔 문장들을 정리해 봐야겠다.",
            "어려운 부분이 있어서 두 번 읽었다. 그래도 끝까지 붙잡고 있으니 흩어져 있던 이야기들이 하나로 이어지는 순간이 왔다. 이 맛에 책을 읽는다.",
            "예전에 읽었을 때와 완전히 다르게 읽힌다. 그때는 줄거리만 따라갔다면 지금은 인물 한 명 한 명의 마음이 보인다.",
            "막연히 알고 있던 것들을 하나씩 짚어 주는 느낌. 읽고 나니 세상을 보는 눈이 조금 넓어진 것 같다.",
            "밑줄 친 문장을 필사 노트에 옮겨 적었다. 손으로 쓰니까 문장이 더 오래 남는다.",
            "가볍게 시작했는데 마지막 몇 장에서 마음이 크게 흔들렸다. 오늘 밤은 이 여운으로 잠들 것 같다."
    };
    private static final String FINISH_NOTE = "드디어 다 읽었다! 마지막 장을 덮고 한참을 멍하니 앉아 있었다.";
    private static final String[] FINISH_NOTES = {
            "완독! 마지막 문장을 몇 번이고 다시 읽었다.",
            "다 읽었다. 한 달 동안 들고 다닌 보람이 있다.",
            "완독 기념으로 좋아하는 문장 세 개를 옮겨 적었다.",
            "끝까지 읽었다. 결말은 예상과 달랐지만 그래서 더 좋았다.",
            "드디어 완독. 다음 책은 이 작가의 다른 책으로 골라야겠다."
    };

    private static final String[] ONE_LINERS = {
            "마지막 장을 덮고 한참을 멍하니 앉아 있었다", "문장 하나하나가 오래 마음에 남는 책",
            "왜 이제야 읽었을까 싶은 책", "생각보다 훨씬 따뜻한 이야기", "두 번 읽으면 또 다른 게 보인다",
            "주변 사람들에게 선물하고 싶은 책", "읽는 내내 질문을 던져 주는 책", "가볍게 펼쳤다가 밤새 읽었다",
            "어려웠지만 끝까지 읽은 보람이 있다", "지친 날 다시 꺼내 읽고 싶은 책"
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

    // 모은 문장: 실제 그 책의 문장만 (책 제목, 문장). 쪽수는 판본마다 달라서 비워 둔다.
    private static final String[][] QUOTES = {
            {"데미안", "새는 알에서 나오려고 투쟁한다. 알은 세계이다."},
            {"어린 왕자", "가장 중요한 것은 눈에 보이지 않아."},
            {"아주 작은 습관의 힘", "습관은 자기 계발의 복리다."},
            {"1984", "전쟁은 평화, 자유는 예속, 무지는 힘."},
            {"이방인", "오늘 엄마가 죽었다. 아니 어쩌면 어제."},
            {"위대한 개츠비", "그리하여 우리는 물결을 거스르는 배처럼, 쉴 새 없이 과거로 떠밀려 가면서도 앞으로 나아가는 것이다."},
            {"연금술사", "무언가를 간절히 원할 때 온 우주는 네 소망이 실현되도록 도와준다."},
            {"모모", "시간은 삶이며, 삶은 우리 마음속에 있는 것이다."}
    };

    @Order(100)
    @EventListener(ApplicationReadyEvent.class)
    public void seed() {
        Optional<User> existing = userRepository.findByEmail(DEMO_EMAIL);
        if (existing.isPresent() && storedVersion() < SEED_VERSION) {
            // 예전 모양의 예시 데이터 → 지우고 새로 넣는다 (진짜 사용자 데이터는 건드리지 않는다)
            resetDemoData();
            existing = Optional.empty();
        }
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
                // 공개는 완독 기록 하나만 (둘러보기에서 같은 책이 여러 번 보이지 않게)
                readingNoteRepository.save(new ReadingNote(demo, book, book.getTitle(), date, page, last, last,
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
            // 공개는 책마다 가장 최근 기록 하나만 (d = 0, 1, 2 가 세 권을 한 번씩)
            readingNoteRepository.save(new ReadingNote(demo, book, book.getTitle(), today.minusDays(d), pages[idx], false, d < 3, content));
        }

        // 읽고 싶은 책 3권
        for (Book book : wishes) {
            shelfBookRepository.save(new ShelfBook(demo, book, book.getTitle(), ShelfStatus.WISH));
        }

        // 모은 문장 8개: 문장마다 실제 그 책으로 연결한다 (책이 없으면 건너뜀)
        for (String[] q : QUOTES) {
            books.stream().filter(b -> b.getTitle().replace(" ", "").contains(q[0].replace(" ", ""))).findFirst()
                    .ifPresent(book -> quoteRepository.save(new Quote(demo, book, book.getTitle(), q[1], null)));
        }

        readingGoalRepository.save(new ReadingGoal(demo, today.getYear(), 12));

        // ===== 2. 다른 독자들의 최근 공개 기록 (최근 10일) =====
        // 체험 계정이 쓰지 않은 책들로, 한 권에 기록 하나씩 → 둘러보기에서 책이 겹치지 않는다
        List<Book> others = new ArrayList<>(books);
        others.removeAll(mine.subList(0, 10));
        Collections.shuffle(others, random);
        List<String> shortPool = shuffled(SHORT_NOTES, random);
        List<String> longPool = shuffled(LONG_NOTES, random);
        List<String> linePool = shuffled(ONE_LINERS, random);
        List<ReadingNote> fresh = new ArrayList<>();
        for (int i = 0; i < others.size(); i++) {
            Book book = others.get(i);
            User reader = readers.get((i + random.nextInt(2)) % readers.size());
            LocalDate date = today.minusDays(i < 6 ? 0 : i < 12 ? 1 : 2 + random.nextInt(9));
            boolean done = random.nextInt(5) == 0;
            String content = done ? FINISH_NOTES[i % FINISH_NOTES.length]
                    : i % 2 == 0 ? shortPool.get(i / 2 % shortPool.size()) : longPool.get(i / 2 % longPool.size());
            fresh.add(readingNoteRepository.save(new ReadingNote(reader, book, book.getTitle(), date,
                    done ? null : 30 + random.nextInt(300), done, true, content)));
            if (done || random.nextInt(3) == 0) {
                reviewRepository.save(new Review(book, reader, linePool.get(i % linePool.size()),
                        6 + random.nextInt(5), null, false));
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
        saveVersion();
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

    // BOOKS 목록의 책을 준비한다: DB 에 같은 제목이 있으면 쓰고, 없으면 카카오에서 찾아 등록 (안 되면 표지 없이)
    private List<Book> prepareBooks() {
        List<Book> existing = bookRepository.findAll();
        List<Book> books = new ArrayList<>();
        for (int i = 0; i < BOOKS.length; i++) {
            String[] b = BOOKS[i];
            Book book = existing.stream().filter(x -> x.getTitle().equals(b[0])).findFirst().orElse(null);
            if (book == null) {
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

    private static List<String> shuffled(String[] items, Random random) {
        List<String> list = new ArrayList<>(Arrays.asList(items));
        Collections.shuffle(list, random);
        return list;
    }

    // ----- 예시 데이터 버전 (작은 표 하나에 숫자만 적어 둔다) -----
    private int storedVersion() {
        jdbc.execute("CREATE TABLE IF NOT EXISTS demo_seed_version (version INT NOT NULL)");
        Integer v = jdbc.query("SELECT max(version) FROM demo_seed_version", rs -> rs.next() ? (Integer) rs.getObject(1) : null);
        return v == null ? 1 : v;
    }

    private void saveVersion() {
        jdbc.execute("CREATE TABLE IF NOT EXISTS demo_seed_version (version INT NOT NULL)");
        jdbc.update("DELETE FROM demo_seed_version");
        jdbc.update("INSERT INTO demo_seed_version (version) VALUES (?)", SEED_VERSION);
    }

    // 체험 계정 + 예시 독자(카카오 번호가 음수)와 그들의 기록·리뷰·댓글·공감·팔로우를 모두 지운다
    private void resetDemoData() {
        List<User> demoUsers = userRepository.findAll().stream()
                .filter(u -> DEMO_EMAIL.equals(u.getEmail()) || (u.getKakaoId() != null && u.getKakaoId() < 0))
                .toList();
        for (User u : demoUsers) {
            accountService.deleteAllData(u.getId());
        }
        log.info("[체험 데이터] 예전 예시 데이터를 지웠어요. (예시 독자 {}명) 새로 넣습니다.", demoUsers.size());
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
