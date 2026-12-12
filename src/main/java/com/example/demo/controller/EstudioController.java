package com.example.demo.controller;

import com.example.demo.dto.CursoDetalleResponse;
import com.example.demo.dto.CursoDto;
import com.example.demo.dto.CursoRequest;
import com.example.demo.dto.QuizPreguntasResponse;
import com.example.demo.service.EstudioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class EstudioController {

    private final EstudioService estudioService;

    public EstudioController(EstudioService estudioService) {
        this.estudioService = estudioService;
    }

    @GetMapping("/cursos")
    public ResponseEntity<List<CursoDto>> listarCursos() {
        return ResponseEntity.ok(estudioService.listarCursos());
    }

    @GetMapping("/cursos/{cursoId}")
    public ResponseEntity<CursoDetalleResponse> obtenerCursoDetalle(@PathVariable Long cursoId) {
        return ResponseEntity.ok(estudioService.obtenerCursoDetalle(cursoId));
    }

    @PostMapping("/cursos")
    public ResponseEntity<CursoDto> crearCurso(@Valid @RequestBody CursoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(estudioService.crearCurso(request));
    }

    @PutMapping("/cursos/{cursoId}")
    public ResponseEntity<CursoDto> actualizarCurso(
            @PathVariable Long cursoId,
            @Valid @RequestBody CursoRequest request) {
        return ResponseEntity.ok(estudioService.actualizarCurso(cursoId, request));
    }

    @DeleteMapping("/cursos/{cursoId}")
    public ResponseEntity<Void> eliminarCurso(@PathVariable Long cursoId) {
        estudioService.eliminarCurso(cursoId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/quizzes/{quizId}/preguntas")
    public ResponseEntity<QuizPreguntasResponse> obtenerPreguntasPorQuiz(@PathVariable Long quizId) {
        return ResponseEntity.ok(estudioService.obtenerPreguntasPorQuiz(quizId));
    }
}
