package com.example.demo.dto;

import com.example.demo.entity.ResultadoQuiz;

public record ResultadoQuizDto(
        Long id,
        Long usuarioId,
        Long quizId,
        String tituloQuiz,
        int aciertos,
        int totalPreguntas,
        int porcentaje,
        Long fecha
) {
    public static ResultadoQuizDto from(ResultadoQuiz resultado) {
        int total = resultado.getTotalPreguntas();
        int porcentaje = total == 0 ? 0 : (resultado.getAciertos() * 100) / total;
        return new ResultadoQuizDto(
                resultado.getId(),
                resultado.getUsuario().getId(),
                resultado.getQuiz().getId(),
                resultado.getQuiz().getTitulo(),
                resultado.getAciertos(),
                total,
                porcentaje,
                resultado.getFecha()
        );
    }
}
