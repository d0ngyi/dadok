package com.dadok.dto;

import com.dadok.entity.User;

public record UserResponseDTO(Long id, String nickname) {

    public static UserResponseDTO from(User user) {
        return new UserResponseDTO(user.getId(), user.getNickname());
    }
}
