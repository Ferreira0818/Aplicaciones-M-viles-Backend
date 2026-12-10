package com.example.demo.controller;

import com.example.demo.dto.GuardarResultadoRequest;
import com.example.demo.dto.ResultadoQuizDto;
import com.example.demo.service.ResultadoQuizService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resultados")
public class ResultadoQuizController {

    private final ResultadoQuizService resultadoQuizService;

    public ResultadoQuizController(ResultadoQuizService resultadoQuizService) {
        this.resultadoQuizService = resultadoQuizService;
    }

    @PostMapping
    public ResponseEntity<ResultadoQuizDto> guardarResultado(
            Authentication authentication,
            @Valid @RequestBody GuardarResultadoRequest request) {
        ResultadoQuizDto guardado = resultadoQuizService.guardarResultado(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @GetMapping
    public ResponseEntity<List<ResultadoQuizDto>> listarMisResultados(Authentication authentication) {
        return ResponseEntity.ok(resultadoQuizService.listarResultadosUsuario(authentication.getName()));
    }
}
