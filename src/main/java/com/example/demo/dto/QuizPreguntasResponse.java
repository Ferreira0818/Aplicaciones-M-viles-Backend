package com.example.demo.dto;

import java.util.List;

public record QuizPreguntasResponse(QuizDto quiz, List<PreguntaDto> preguntas) {
}
