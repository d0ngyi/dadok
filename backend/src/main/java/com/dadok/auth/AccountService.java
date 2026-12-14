package com.dadok.auth;

import com.dadok.community.FollowRepository;
import com.dadok.community.NoteCommentRepository;
import com.dadok.entity.User;
import com.dadok.report.Report;
import com.dadok.report.ReportRepository;
import com.dadok.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// 내 계정 관리: 비밀번호 바꾸기, 회원 탈퇴
@Service
@RequiredArgsConstructor
public class AccountService {

    private final UserRepository userRepository;
    private final ReadingNoteRepository readingNoteRepository;
    private final ReviewRepository reviewRepository;
    private final QuoteRepository quoteRepository;
    private final ShelfBookRepository shelfBookRepository;
    private final ReadingGoalRepository readingGoalRepository;
    private final NoteLikeRepository noteLikeRepository;
    private final ReportRepository reportRepository;
    private final NoteCommentRepository commentRepository;
    private final FollowRepository followRepository;
    private final AuthTokenRepository authTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbc;

    @Transactional
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = find(userId);
        if (user.getPassword() == null) {
            throw new IllegalArgumentException("카카오로 가입한 계정은 비밀번호가 없어요.");
        }
        if (currentPassword == null || !passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("지금 비밀번호가 맞지 않아요.");
        }
        AuthService.validatePassword(newPassword);
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new IllegalArgumentException("지금과 다른 비밀번호로 정해 주세요.");
        }
        user.changePassword(passwordEncoder.encode(newPassword)); // 변경 감지로 UPDATE
    }

    /**
     * 회원 탈퇴: 이 회원의 모든 데이터를 지운다 (되돌릴 수 없음)
     * 다른 표가 회원/노트를 가리키고 있으면 지울 수 없으므로, 가리키는 쪽부터 순서대로 지운다.
     */
    @Transactional
    public void withdraw(Long userId, String password) {
        User user = find(userId);
        if (user.getPassword() != null && (password == null || !passwordEncoder.matches(password, user.getPassword()))) {
            throw new IllegalArgumentException("비밀번호가 맞지 않아요.");
        }
        deleteAllData(user);
    }

    /**
     * 회원과 그 회원의 모든 데이터를 지운다. (탈퇴, 그리고 체험 데이터를 새로 넣을 때 예시 독자 지우기에 쓴다)
     */
    @Transactional
    public void deleteAllData(Long userId) {
        deleteAllData(find(userId));
    }

    private void deleteAllData(User user) {
        Long userId = user.getId();
        List<Long> noteIds = readingNoteRepository.findIdsByUserId(userId);
        List<Long> reviewIds = reviewRepository.findIdsByUserId(userId);

        noteLikeRepository.deleteAllByUserIdOrNoteIdIn(userId, noteIds.isEmpty() ? List.of(-1L) : noteIds);
        commentRepository.deleteAllByUserIdOrNoteIdIn(userId, noteIds.isEmpty() ? List.of(-1L) : noteIds);
        followRepository.deleteAllByUser(userId);
        authTokenRepository.deleteAllByUserId(userId);
        reportRepository.deleteAllByReporterId(userId);
        if (!noteIds.isEmpty()) reportRepository.deleteAllByTarget(Report.TargetType.NOTE, noteIds);
        if (!reviewIds.isEmpty()) reportRepository.deleteAllByTarget(Report.TargetType.REVIEW, reviewIds);
        readingNoteRepository.deleteAllByUserId(userId);
        reviewRepository.deleteAllByUserId(userId);
        quoteRepository.deleteAllByUserId(userId);
        shelfBookRepository.deleteAllByUserId(userId);
        readingGoalRepository.deleteAllByUserId(userId);
        deleteLegacyRows(userId);
        userRepository.delete(user);
    }

    // 예전 구조의 표(완독/읽고 싶은 책)에 남은 줄이 있으면 회원을 지울 수 없어서 같이 지운다
    private void deleteLegacyRows(Long userId) {
        for (String table : List.of("finished_book", "wish_book")) {
            Boolean exists = jdbc.queryForObject("SELECT to_regclass(?) IS NOT NULL", Boolean.class, table);
            if (Boolean.TRUE.equals(exists)) {
                jdbc.update("DELETE FROM " + table + " WHERE user_id = ?", userId);
            }
        }
    }

    private User find(Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
}
