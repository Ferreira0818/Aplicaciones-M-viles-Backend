package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CursoRequest(
        @NotBlank(message = "El nombre del curso es obligatorio")
        @Size(min = 3, max = 150, message = "El nombre del curso debe tener entre 3 y 150 caracteres")
        String nombre,

        @NotBlank(message = "La descripción del curso es obligatoria")
        @Size(min = 5, max = 1000, message = "La descripción debe tener entre 5 y 1000 caracteres")
        String descripcion
) {
    public CursoRequest {
        nombre = nombre == null ? null : nombre.trim();
        descripcion = descripcion == null ? null : descripcion.trim();
    }
}
