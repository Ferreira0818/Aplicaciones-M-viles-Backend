package com.example.demo.service;

import com.example.demo.dto.GuardarResultadoRequest;
import com.example.demo.dto.ResultadoQuizDto;
import com.example.demo.entity.Quiz;
import com.example.demo.entity.ResultadoQuiz;
import com.example.demo.entity.Usuario;
import com.example.demo.exception.ApiException;
import com.example.demo.repository.QuizRepository;
import com.example.demo.repository.ResultadoQuizRepository;
import com.example.demo.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ResultadoQuizService {

    private final ResultadoQuizRepository resultadoQuizRepository;
    private final UsuarioRepository usuarioRepository;
    private final QuizRepository quizRepository;

    public ResultadoQuizService(
            ResultadoQuizRepository resultadoQuizRepository,
            UsuarioRepository usuarioRepository,
            QuizRepository quizRepository) {
        this.resultadoQuizRepository = resultadoQuizRepository;
        this.usuarioRepository = usuarioRepository;
        this.quizRepository = quizRepository;
    }

    @Transactional
    public ResultadoQuizDto guardarResultado(String emailUsuario, GuardarResultadoRequest request) {
        if (request.aciertos() > request.totalPreguntas()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Los aciertos no pueden superar el total de preguntas");
        }
        if (request.fecha() != null && request.fecha() <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La fecha debe ser un timestamp válido");
        }

        Usuario usuario = buscarUsuarioPorEmail(emailUsuario);
        Quiz quiz = quizRepository.findById(request.quizId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Quiz no encontrado"));

        long fecha = request.fecha() != null ? request.fecha() : System.currentTimeMillis();
        ResultadoQuiz resultado = new ResultadoQuiz(
                usuario,
                quiz,
                request.aciertos(),
                request.totalPreguntas(),
                fecha
        );

        ResultadoQuiz guardado = resultadoQuizRepository.save(resultado);
        return ResultadoQuizDto.from(guardado);
    }

    @Transactional(readOnly = true)
    public List<ResultadoQuizDto> listarResultadosUsuario(String emailUsuario) {
        Usuario usuario = buscarUsuarioPorEmail(emailUsuario);
        return resultadoQuizRepository.findByUsuario_IdOrderByFechaDesc(usuario.getId()).stream()
                .map(ResultadoQuizDto::from)
                .toList();
    }

    private Usuario buscarUsuarioPorEmail(String emailUsuario) {
        return usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
    }
}
