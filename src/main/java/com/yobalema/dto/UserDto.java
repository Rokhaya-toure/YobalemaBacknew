package com.yobalema.dto;

import com.yobalema.entity.User;

import java.util.Set;

public record UserDto(Long id, String nom, String prenom, String email, String telephone, Set<String> roles) {
    public static UserDto from(User u) {
        return new UserDto(u.getId(), u.getNom(), u.getPrenom(), u.getEmail(), u.getTelephone(), u.getRoles());
    }
}
