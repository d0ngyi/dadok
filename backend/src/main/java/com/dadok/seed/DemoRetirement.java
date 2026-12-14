package com.dadok.seed;

import com.dadok.entity.User;
import com.dadok.repository.ReadingNoteRepository;
import com.dadok.repository.ReviewRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

/**
 * 체험(예시) 데이터를 진짜 사용자 글로 조금씩 바꿔 나가기 (줄 서기 방식)
 *
 * - 진짜 사용자가 공개 기록을 하나 올리면 → 가장 오래된 예시 공개 기록 하나를 숨긴다.
 * - 진짜 사용자가 리뷰를 하나 쓰면 → 가장 오래된 예시 리뷰 하나를 숨긴다.
 * - 지우는 게 아니라 "숨김"이라 되돌릴 수 있고, 진짜 사용자가 단 댓글·공감도 DB 에는 남는다.
 * - 예시 독자 = DemoDataSeeder 가 만든 카카오 번호가 음수인 독자 + 체험 계정(demo@dadok.com)
 * - 끄고 싶으면 dadok.demo.retire=false (환경 변수 DADOK_DEMO_RETIRE=false)
 * - 예시 데이터가 없으면 아무 일도 하지 않는다.
 */
@Slf4j
@Component
public class DemoRetirement {

    private final ReadingNoteRepository readingNoteRepository;
    private final ReviewRepository reviewRepository;
    private final boolean enabled;

    public DemoRetirement(ReadingNoteRepository readingNoteRepository, ReviewRepository reviewRepository,
                          @Value("${dadok.demo.retire:true}") boolean enabled) {
        this.readingNoteRepository = readingNoteRepository;
        this.reviewRepository = reviewRepository;
        this.enabled = enabled;
    }

    public static boolean isDemo(User user) {
        return (user.getKakaoId() != null && user.getKakaoId() < 0)
                || DemoDataSeeder.DEMO_EMAIL.equals(user.getEmail());
    }

    // 진짜 사용자가 공개 기록을 올렸을 때 (호출하는 쪽의 트랜잭션 안에서 숨김이 저장된다)
    public void onPublicNote(User author) {
        if (!enabled || isDemo(author)) return;
        readingNoteRepository.findDemoQueue(DemoDataSeeder.DEMO_EMAIL, PageRequest.of(0, 1)).stream().findFirst()
                .ifPresent(note -> {
                    note.hide();
                    log.info("[체험 데이터] 진짜 기록이 올라와서 예시 기록 하나를 숨겼어요. (기록 번호 {})", note.getId());
                });
    }

    // 진짜 사용자가 리뷰를 썼을 때
    public void onReview(User author) {
        if (!enabled || isDemo(author)) return;
        reviewRepository.findDemoQueue(DemoDataSeeder.DEMO_EMAIL, PageRequest.of(0, 1)).stream().findFirst()
                .ifPresent(review -> {
                    review.hide();
                    log.info("[체험 데이터] 진짜 리뷰가 올라와서 예시 리뷰 하나를 숨겼어요. (리뷰 번호 {})", review.getId());
                });
    }
}
