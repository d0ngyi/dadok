package com.dadok.service;

import com.dadok.dto.NicknameCheckResponseDTO;
import com.dadok.entity.User;
import com.dadok.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.regex.Pattern;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class UserService {

    // 한글, 영문, 숫자, 밑줄(_)만 2~12자
    private static final Pattern NICKNAME_RULE = Pattern.compile("^[가-힣a-zA-Z0-9_]{2,12}$");

    private final UserRepository userRepository;

    public User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    // 닉네임을 쓸 수 있는지 검사. userId 는 로그인했으면 내 번호 (내 지금 닉네임은 중복으로 치지 않게)
    public NicknameCheckResponseDTO check(String rawNickname, Long userId) {
        String nickname = rawNickname == null ? "" : rawNickname.trim();
        if (!NICKNAME_RULE.matcher(nickname).matches()) {
            return new NicknameCheckResponseDTO(false, "한글, 영문, 숫자, _ 로 2~12자까지 쓸 수 있어요.");
        }
        boolean taken = userId != null
                ? userRepository.existsByNicknameAndIdNot(nickname, userId)
                : userRepository.existsByNickname(nickname);
        if (taken) {
            return new NicknameCheckResponseDTO(false, "이미 다른 독자가 쓰고 있는 닉네임이에요.");
        }
        return new NicknameCheckResponseDTO(true, "멋진 닉네임이에요!");
    }

    @Transactional
    public User changeNickname(Long userId, String rawNickname) {
        NicknameCheckResponseDTO result = check(rawNickname, userId);
        if (!result.available()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, result.message());
        }
        User user = findUser(userId);
        user.changeNickname(rawNickname.trim()); // 변경 감지로 자동 UPDATE
        return user;
    }
}
