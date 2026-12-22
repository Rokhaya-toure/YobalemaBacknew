package com.yobalema.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateProfileRequest(@NotBlank String prenom, @NotBlank String nom, String telephone) {
}
