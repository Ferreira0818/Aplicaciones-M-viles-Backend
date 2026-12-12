package com.example.demo.repository;

import com.example.demo.entity.ResultadoQuiz;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResultadoQuizRepository extends JpaRepository<ResultadoQuiz, Long> {
    @EntityGraph(attributePaths = {"quiz", "usuario"})
    List<ResultadoQuiz> findByUsuario_IdOrderByFechaDesc(Long usuarioId);
    void deleteByUsuario_Id(Long usuarioId);
}
