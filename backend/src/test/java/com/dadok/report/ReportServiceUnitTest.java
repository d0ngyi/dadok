package com.dadok.report;

import com.dadok.entity.ReadingNote;
import com.dadok.entity.User;
import com.dadok.repository.ReadingNoteRepository;
import com.dadok.repository.ReviewRepository;
import com.dadok.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class ReportServiceUnitTest {

    @Mock ReportRepository reportRepository;
    @Mock ReadingNoteRepository readingNoteRepository;
    @Mock ReviewRepository reviewRepository;
    @Mock UserRepository userRepository;

    @InjectMocks
    ReportService reportService;

    final User writer = withId(new User(-2L, "작성자"), 2L);
    final User reporter = withId(new User(-1L, "신고자"), 1L);
    final ReadingNote note = withId(new ReadingNote(writer, null, "책", LocalDate.now(), null, false, true, "광고 글"), 10L);
    final ReportRequestDTO dto = new ReportRequestDTO(Report.TargetType.NOTE, 10L, Report.Reason.SPAM);

    @Test
    void 내_글은_신고할_수_없다() {
        given(readingNoteRepository.findById(10L)).willReturn(Optional.of(note));
        assertThatThrownBy(() -> reportService.report(2L, dto)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 같은_글을_두_번_신고하면_409() {
        given(readingNoteRepository.findById(10L)).willReturn(Optional.of(note));
        given(reportRepository.existsByReporterIdAndTargetTypeAndTargetId(1L, Report.TargetType.NOTE, 10L)).willReturn(true);
        assertThatThrownBy(() -> reportService.report(1L, dto)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void 세_번째_신고에서_자동으로_숨겨진다() {
        given(readingNoteRepository.findById(10L)).willReturn(Optional.of(note));
        given(userRepository.findById(1L)).willReturn(Optional.of(reporter));
        given(reportRepository.countByTargetTypeAndTargetId(Report.TargetType.NOTE, 10L)).willReturn(3L);

        reportService.report(1L, dto);

        assertThat(note.isHidden()).isTrue();
    }

    private static <T> T withId(T entity, Long id) {
        ReflectionTestUtils.setField(entity, "id", id);
        return entity;
    }
}
