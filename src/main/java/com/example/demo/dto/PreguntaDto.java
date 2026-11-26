package com.example.demo.dto;

import com.example.demo.entity.Pregunta;

import java.util.List;

public record PreguntaDto(
        Long id,
        Long quizId,
        String enunciado,
        List<String> opciones,
        int indiceCorrecto,
        String justificacionLegal
) {
    public static PreguntaDto from(Pregunta pregunta) {
        return new PreguntaDto(
                pregunta.getId(),
                pregunta.getQuizId(),
                pregunta.getEnunciado(),
                List.of(
                        pregunta.getOpcionA(),
                        pregunta.getOpcionB(),
                        pregunta.getOpcionC(),
                        pregunta.getOpcionD()
                ),
                pregunta.getIndiceCorrecto(),
                pregunta.getJustificacionLegal()
        );
    }
}
