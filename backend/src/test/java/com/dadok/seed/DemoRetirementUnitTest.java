package com.dadok.seed;

import com.dadok.entity.ReadingNote;
import com.dadok.entity.User;
import com.dadok.repository.ReadingNoteRepository;
import com.dadok.repository.ReviewRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class DemoRetirementUnitTest {

    private final ReadingNoteRepository notes = mock(ReadingNoteRepository.class);
    private final ReviewRepository reviews = mock(ReviewRepository.class);

    private ReadingNote demoNote() {
        User reader = new User(-3L, "예시독자");
        return new ReadingNote(reader, null, "책", LocalDate.now(), null, false, true, "예시 기록");
    }

    @Test
    void 진짜_사용자가_공개_기록을_올리면_가장_오래된_예시_기록이_숨겨진다() {
        ReadingNote oldest = demoNote();
        given(notes.findDemoQueue(eq(DemoDataSeeder.DEMO_EMAIL), any())).willReturn(List.of(oldest));

        new DemoRetirement(notes, reviews, true).onPublicNote(User.ofEmail("real@ex.com", "pw", "진짜"));

        assertThat(oldest.isHidden()).isTrue();
    }

    @Test
    void 예시_독자나_체험_계정이_쓰면_아무것도_숨기지_않는다() {
        DemoRetirement retirement = new DemoRetirement(notes, reviews, true);
        retirement.onPublicNote(new User(-1L, "예시독자"));
        retirement.onPublicNote(User.ofEmail(DemoDataSeeder.DEMO_EMAIL, "pw", "다독체험"));
        retirement.onReview(new User(-2L, "예시독자2"));

        verify(notes, never()).findDemoQueue(any(), any());
        verify(reviews, never()).findDemoQueue(any(), any());
    }

    @Test
    void 꺼져_있으면_아무것도_하지_않는다() {
        new DemoRetirement(notes, reviews, false).onPublicNote(new User(7L, "카카오회원"));
        verify(notes, never()).findDemoQueue(any(), any());
    }

    @Test
    void 예시_데이터가_없으면_조용히_넘어간다() {
        given(notes.findDemoQueue(any(), any())).willReturn(List.of());
        new DemoRetirement(notes, reviews, true).onPublicNote(new User(7L, "카카오회원"));
    }
}
