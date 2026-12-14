package com.dadok.community;

import com.dadok.entity.ReadingNote;
import com.dadok.entity.User;
import com.dadok.repository.ReadingNoteRepository;
import com.dadok.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// 공개 노트의 댓글: 보기는 누구나, 쓰기는 로그인한 사람, 지우기는 쓴 사람 또는 노트 주인
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CommentService {

    private final NoteCommentRepository commentRepository;
    private final ReadingNoteRepository readingNoteRepository;
    private final UserRepository userRepository;

    public List<CommentResponseDTO> list(Long noteId, Long viewerId) {
        findPublicNote(noteId);
        return commentRepository.findAllByNoteIdOrderByCreatedAtAscIdAsc(noteId).stream()
                .map(c -> CommentResponseDTO.from(c, viewerId))
                .toList();
    }

    @Transactional
    public CommentResponseDTO add(Long userId, Long noteId, String content) {
        String text = content == null ? "" : content.trim();
        if (text.isEmpty()) throw new IllegalArgumentException("댓글 내용을 적어 주세요.");
        if (text.length() > NoteComment.MAX_LENGTH) {
            throw new IllegalArgumentException("댓글은 " + NoteComment.MAX_LENGTH + "자까지 쓸 수 있어요.");
        }
        ReadingNote note = findPublicNote(noteId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return CommentResponseDTO.from(commentRepository.save(new NoteComment(note, user, text)), userId);
    }

    @Transactional
    public void delete(Long userId, Long commentId) {
        NoteComment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "댓글을 찾을 수 없어요."));
        boolean mine = comment.getUser().getId().equals(userId);
        boolean onMyNote = comment.getNote().getUser().getId().equals(userId);
        if (!mine && !onMyNote) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "내 댓글이나 내 노트의 댓글만 지울 수 있어요.");
        }
        commentRepository.delete(comment);
    }

    // 공개 중이고 숨겨지지 않은 노트만 (비공개로 바꾸면 댓글도 같이 안 보인다)
    private ReadingNote findPublicNote(Long noteId) {
        return readingNoteRepository.findById(noteId)
                .filter(n -> n.isPublicNote() && !n.isHidden())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "글을 찾을 수 없어요."));
    }
}
