package com.example.demo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record GuardarResultadoRequest(
        @NotNull(message = "El id del quiz es obligatorio")
        Long quizId,

        @Min(value = 0, message = "Los aciertos no pueden ser negativos")
        int aciertos,

        @Min(value = 1, message = "El total de preguntas debe ser mayor a 0")
        int totalPreguntas,

        Long fecha
) {
}
