package com.example.demo.dto;

import com.example.demo.entity.Quiz;

public record QuizDto(Long id, Long unidadId, String titulo) {
    public static QuizDto from(Quiz quiz) {
        return new QuizDto(quiz.getId(), quiz.getUnidadId(), quiz.getTitulo());
    }
}
