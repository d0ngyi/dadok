package com.dadok.dto;

import com.dadok.entity.User;

// nicknameSet: 닉네임을 직접 정했는지 (false 면 프론트가 닉네임 설정 화면으로 보낸다)
public record UserResponseDTO(Long id, String nickname, boolean nicknameSet) {

    public static UserResponseDTO from(User user) {
        return new UserResponseDTO(user.getId(), user.getNickname(), user.isNicknameSet());
    }
}
