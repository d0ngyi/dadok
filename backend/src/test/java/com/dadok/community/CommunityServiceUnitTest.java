package com.dadok.community;

import com.dadok.entity.ReadingNote;
import com.dadok.entity.User;
import com.dadok.repository.ReadingNoteRepository;
import com.dadok.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class CommunityServiceUnitTest {

    @Mock NoteCommentRepository commentRepository;
    @Mock ReadingNoteRepository readingNoteRepository;
    @Mock UserRepository userRepository;

    @InjectMocks
    CommentService commentService;

    final User writer = withId(new User(-2L, "노트주인"), 2L);
    final User commenter = withId(new User(-1L, "댓글러"), 1L);
    final User stranger = withId(new User(-3L, "지나가는사람"), 3L);
    final ReadingNote publicNote = withId(new ReadingNote(writer, null, "책", LocalDate.now(), null, false, true, "좋은 문장"), 10L);
    final ReadingNote privateNote = withId(new ReadingNote(writer, null, "책", LocalDate.now(), null, false, false, "나만 보기"), 11L);

    @Test
    void 빈_댓글은_400() {
        assertThatThrownBy(() -> commentService.add(1L, 10L, "   ")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 너무_긴_댓글은_400() {
        String tooLong = "가".repeat(NoteComment.MAX_LENGTH + 1);
        assertThatThrownBy(() -> commentService.add(1L, 10L, tooLong)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 비공개_노트에는_댓글을_달_수_없다() {
        given(readingNoteRepository.findById(11L)).willReturn(Optional.of(privateNote));
        assertThatThrownBy(() -> commentService.add(1L, 11L, "안녕하세요"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void 댓글은_앞뒤_공백을_지우고_저장한다() {
        given(readingNoteRepository.findById(10L)).willReturn(Optional.of(publicNote));
        given(userRepository.findById(1L)).willReturn(Optional.of(commenter));
        given(commentRepository.save(any(NoteComment.class))).willAnswer(inv -> withId(inv.getArgument(0), 100L));

        CommentResponseDTO saved = commentService.add(1L, 10L, "  공감해요  ");

        assertThat(saved.content()).isEqualTo("공감해요");
        assertThat(saved.deletable()).isTrue();
    }

    @Test
    void 노트_주인은_남의_댓글도_지울_수_있다() {
        NoteComment comment = withId(new NoteComment(publicNote, commenter, "댓글"), 100L);
        given(commentRepository.findById(100L)).willReturn(Optional.of(comment));

        commentService.delete(2L, 100L);

        then(commentRepository).should().delete(comment);
    }

    @Test
    void 상관없는_사람은_댓글을_지울_수_없다() {
        NoteComment comment = withId(new NoteComment(publicNote, commenter, "댓글"), 100L);
        given(commentRepository.findById(100L)).willReturn(Optional.of(comment));

        assertThatThrownBy(() -> commentService.delete(3L, 100L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
        then(commentRepository).should(never()).delete(any());
    }

    @Test
    void 나_자신은_팔로우할_수_없다() {
        ProfileService profileService = new ProfileService(userRepository, null, readingNoteRepository, null);
        assertThatThrownBy(() -> profileService.follow(1L, 1L)).isInstanceOf(IllegalArgumentException.class);
    }

    private static <T> T withId(T entity, Long id) {
        ReflectionTestUtils.setField(entity, "id", id);
        return entity;
    }
}
