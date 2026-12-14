package com.dadok.report;

import com.dadok.entity.ReadingNote;
import com.dadok.entity.Review;
import com.dadok.entity.User;
import com.dadok.repository.ReadingNoteRepository;
import com.dadok.repository.ReviewRepository;
import com.dadok.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * 공개 글 신고. 관리자 화면이 아직 없으므로, 서로 다른 3명이 신고하면 자동으로 숨긴다.
 * (숨긴 글은 둘러보기·리뷰 목록에서 빠지고, 쓴 사람의 내 독서노트에는 그대로 남는다)
 */
@Service
@RequiredArgsConstructor
public class ReportService {

    static final int HIDE_THRESHOLD = 3;

    private final ReportRepository reportRepository;
    private final ReadingNoteRepository readingNoteRepository;
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;

    @Transactional
    public void report(Long userId, ReportRequestDTO dto) {
        if (dto.targetType() == null || dto.targetId() == null) {
            throw new IllegalArgumentException("무엇을 신고할지 알려 주세요.");
        }
        Report.Reason reason = dto.reason() != null ? dto.reason() : Report.Reason.OTHER;

        // 1. 신고할 글 찾기 (공개된 글만, 내 글은 신고할 수 없다)
        Runnable hide;
        Long writerId;
        if (dto.targetType() == Report.TargetType.NOTE) {
            ReadingNote note = readingNoteRepository.findById(dto.targetId())
                    .filter(ReadingNote::isPublicNote)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "글을 찾을 수 없어요."));
            writerId = note.getUser().getId();
            hide = note::hide;
        } else {
            Review review = reviewRepository.findById(dto.targetId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "리뷰를 찾을 수 없어요."));
            writerId = review.getUser().getId();
            hide = review::hide;
        }
        if (writerId.equals(userId)) {
            throw new IllegalArgumentException("내 글은 신고할 수 없어요.");
        }

        // 2. 같은 사람이 같은 글을 두 번 신고하지 못하게
        if (reportRepository.existsByReporterIdAndTargetTypeAndTargetId(userId, dto.targetType(), dto.targetId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 신고한 글이에요.");
        }
        User reporter = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        reportRepository.save(new Report(reporter, dto.targetType(), dto.targetId(), reason));

        // 3. 신고가 쌓이면 자동으로 숨김 (변경 감지로 UPDATE)
        if (reportRepository.countByTargetTypeAndTargetId(dto.targetType(), dto.targetId()) >= HIDE_THRESHOLD) {
            hide.run();
        }
    }
}
