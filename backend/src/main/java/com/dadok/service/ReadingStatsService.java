package com.dadok.service;

import com.dadok.dto.ReadingStatsResponseDTO;
import com.dadok.entity.ShelfBook;
import com.dadok.entity.ShelfStatus;
import com.dadok.entity.ReadingGoal;
import com.dadok.entity.ReadingNote;
import com.dadok.entity.User;
import com.dadok.repository.ShelfBookRepository;
import com.dadok.repository.ReadingGoalRepository;
import com.dadok.repository.ReadingNoteRepository;
import com.dadok.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.*;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ReadingStatsService {

    private final ReadingNoteRepository readingNoteRepository;
    private final ShelfBookRepository shelfBookRepository;
    private final ReadingGoalRepository readingGoalRepository;
    private final UserRepository userRepository;

    public ReadingStatsResponseDTO getStats(Long userId, int year) {
        List<ReadingNote> notes = readingNoteRepository.findAllByUserIdOrderByReadDateDescIdDesc(userId);
        List<ShelfBook> finished = shelfBookRepository.findAllByUserIdAndStatusOrderByFinishedDateDesc(userId, ShelfStatus.FINISHED);

        // 월별 개수: 크기 12 배열에 해당 달 칸을 +1 (index 0 = 1월)
        int[] monthlyNotes = new int[12];
        notes.stream()
                .filter(n -> n.getReadDate().getYear() == year)
                .forEach(n -> monthlyNotes[n.getReadDate().getMonthValue() - 1]++);

        int[] monthlyFinished = new int[12];
        finished.stream()
                .filter(f -> f.getFinishedDate() != null && f.getFinishedDate().getYear() == year)
                .forEach(f -> monthlyFinished[f.getFinishedDate().getMonthValue() - 1]++);

        // 연속 기록: 기록한 "날짜"만 모아서 (하루에 여러 번 써도 하루로)
        Set<LocalDate> days = new HashSet<>();
        notes.forEach(n -> days.add(n.getReadDate()));

        LocalDate today = LocalDate.now();
        Integer goal = readingGoalRepository.findByUserIdAndYear(userId, year)
                .map(ReadingGoal::getTargetBooks)
                .orElse(null);

        return new ReadingStatsResponseDTO(
                year,
                goal,
                Arrays.stream(monthlyFinished).sum(),
                Arrays.stream(monthlyNotes).sum(),
                Arrays.stream(monthlyFinished).boxed().toList(),
                Arrays.stream(monthlyNotes).boxed().toList(),
                currentStreak(days, today),
                longestStreak(days),
                days.contains(today)
        );
    }

    // 오늘(오늘 안 썼으면 어제)부터 하루씩 거슬러 올라가며 기록이 있는 날을 센다
    private int currentStreak(Set<LocalDate> days, LocalDate today) {
        LocalDate day = days.contains(today) ? today : today.minusDays(1);
        int count = 0;
        while (days.contains(day)) {
            count++;
            day = day.minusDays(1);
        }
        return count;
    }

    // 날짜를 정렬해서, 전날과 하루 차이면 이어서 세고 아니면 1부터 다시
    private int longestStreak(Set<LocalDate> days) {
        List<LocalDate> sorted = new ArrayList<>(days);
        Collections.sort(sorted);
        int longest = 0;
        int run = 0;
        LocalDate prev = null;
        for (LocalDate day : sorted) {
            run = (prev != null && prev.plusDays(1).equals(day)) ? run + 1 : 1;
            longest = Math.max(longest, run);
            prev = day;
        }
        return longest;
    }

    // 연간 목표 설정 (이미 있으면 바꾸고, 없으면 새로 만든다)
    @Transactional
    public void setGoal(Long userId, int year, int targetBooks) {
        if (targetBooks < 1 || targetBooks > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "목표는 1권에서 1000권 사이로 정해 주세요.");
        }
        readingGoalRepository.findByUserIdAndYear(userId, year)
                .ifPresentOrElse(
                        goal -> goal.changeTarget(targetBooks),
                        () -> {
                            User user = userRepository.findById(userId)
                                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
                            readingGoalRepository.save(new ReadingGoal(user, year, targetBooks));
                        });
    }
}
