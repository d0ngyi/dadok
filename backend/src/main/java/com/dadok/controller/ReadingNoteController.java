package com.dadok.controller;

import com.dadok.dto.NoteVisibilityRequestDTO;
import com.dadok.dto.ReadingNoteCreateRequestDTO;
import com.dadok.dto.ReadingNoteUpdateRequestDTO;
import com.dadok.dto.ReadingNoteResponseDTO;
import com.dadok.service.ReadingNoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 독서노트 API (모두 로그인 필요 → SecurityConfig 참고)
@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class ReadingNoteController {

    private final ReadingNoteService readingNoteService;

    // GET /api/notes : 내 독서노트 목록
    @GetMapping
    public List<ReadingNoteResponseDTO> getMyNotes(@AuthenticationPrincipal OAuth2User principal) {
        return readingNoteService.findMyNotes(userId(principal)).stream()
                .map(ReadingNoteResponseDTO::from)
                .toList();
    }

    // POST /api/notes : 독서노트 쓰기
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReadingNoteResponseDTO createNote(@AuthenticationPrincipal OAuth2User principal,
                                             @RequestBody ReadingNoteCreateRequestDTO requestDTO) {
        return ReadingNoteResponseDTO.from(readingNoteService.createNote(userId(principal), requestDTO));
    }

    // DELETE /api/notes/{id} : 내 독서노트 지우기
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNote(@AuthenticationPrincipal OAuth2User principal, @PathVariable Long id) {
        readingNoteService.deleteNote(userId(principal), id);
    }

    // PUT /api/notes/{id} : 기록 수정 { readDate, page, content }
    @PutMapping("/{id}")
    public ReadingNoteResponseDTO updateNote(@AuthenticationPrincipal OAuth2User principal,
                                             @PathVariable Long id,
                                             @RequestBody ReadingNoteUpdateRequestDTO requestDTO) {
        return ReadingNoteResponseDTO.from(readingNoteService.updateNote(userId(principal), id, requestDTO));
    }

    // PATCH /api/notes/{id}/visibility : { publicNote: true/false }
    @PatchMapping("/{id}/visibility")
    public ReadingNoteResponseDTO changeVisibility(@AuthenticationPrincipal OAuth2User principal,
                                                   @PathVariable Long id,
                                                   @RequestBody NoteVisibilityRequestDTO requestDTO) {
        return ReadingNoteResponseDTO.from(
                readingNoteService.changeVisibility(userId(principal), id, requestDTO.publicNote()));
    }

    private Long userId(OAuth2User principal) {
        return ((Number) principal.getAttribute("userId")).longValue();
    }
}
