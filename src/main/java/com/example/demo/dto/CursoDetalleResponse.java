package com.example.demo.dto;

import java.util.List;

public record CursoDetalleResponse(CursoDto curso, List<UnidadConQuizzesDto> unidades) {
    public record UnidadConQuizzesDto(UnidadDto unidad, List<QuizDto> quizzes) {
    }
}
