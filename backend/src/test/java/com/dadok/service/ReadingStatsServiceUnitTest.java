package com.dadok.service;

import com.dadok.dto.ReadingStatsResponseDTO;
import com.dadok.entity.ReadingNote;
import com.dadok.repository.ShelfBookRepository;
import com.dadok.repository.ReadingGoalRepository;
import com.dadok.repository.ReadingNoteRepository;
import com.dadok.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class ReadingStatsServiceUnitTest {

    @Mock ReadingNoteRepository readingNoteRepository;
    @Mock ShelfBookRepository shelfBookRepository;
    @Mock ReadingGoalRepository readingGoalRepository;
    @Mock UserRepository userRepository;

    @InjectMocks
    ReadingStatsService readingStatsService;

    private ReadingNote noteOn(LocalDate date) {
        return new ReadingNote(null, null, "테스트 책", date, null, false, false, "기록");
    }

    @Test
    void 오늘까지_3일_연속이고_예전에_5일_연속이_있었다() {
        LocalDate today = LocalDate.now();
        List<ReadingNote> notes = List.of(
                // 지금 이어지는 3일 (오늘, 어제, 그제) + 같은 날 두 번 쓴 것은 하루로
                noteOn(today), noteOn(today), noteOn(today.minusDays(1)), noteOn(today.minusDays(2)),
                // 한참 전의 5일 연속
                noteOn(today.minusDays(30)), noteOn(today.minusDays(31)), noteOn(today.minusDays(32)),
                noteOn(today.minusDays(33)), noteOn(today.minusDays(34))
        );
        given(readingNoteRepository.findAllByUserIdOrderByReadDateDescIdDesc(1L)).willReturn(notes);
        given(shelfBookRepository.findAllByUserIdAndStatusOrderByFinishedDateDesc(1L, com.dadok.entity.ShelfStatus.FINISHED)).willReturn(List.of());
        given(readingGoalRepository.findByUserIdAndYear(1L, today.getYear())).willReturn(Optional.empty());

        ReadingStatsResponseDTO stats = readingStatsService.getStats(1L, today.getYear());

        assertThat(stats.currentStreak()).isEqualTo(3);
        assertThat(stats.longestStreak()).isEqualTo(5);
        assertThat(stats.recordedToday()).isTrue();
    }

    @Test
    void 오늘_안_썼어도_어제까지_이어졌으면_연속으로_친다() {
        LocalDate today = LocalDate.now();
        given(readingNoteRepository.findAllByUserIdOrderByReadDateDescIdDesc(1L))
                .willReturn(List.of(noteOn(today.minusDays(1)), noteOn(today.minusDays(2))));
        given(shelfBookRepository.findAllByUserIdAndStatusOrderByFinishedDateDesc(1L, com.dadok.entity.ShelfStatus.FINISHED)).willReturn(List.of());
        given(readingGoalRepository.findByUserIdAndYear(1L, today.getYear())).willReturn(Optional.empty());

        ReadingStatsResponseDTO stats = readingStatsService.getStats(1L, today.getYear());

        assertThat(stats.currentStreak()).isEqualTo(2);
        assertThat(stats.recordedToday()).isFalse();
    }
}
