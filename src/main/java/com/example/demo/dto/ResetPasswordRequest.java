package com.example.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ResetPasswordRequest(
        @NotBlank(message = "El correo electrónico es obligatorio")
        @Email(message = "El formato del correo electrónico no es válido")
        String email,

        @NotBlank(message = "La nueva contraseña es obligatoria")
        String newPassword
) {
    public ResetPasswordRequest {
        email = email == null ? null : email.trim();
    }
}
