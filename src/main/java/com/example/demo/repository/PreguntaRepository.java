package com.example.demo.repository;

import com.example.demo.entity.Pregunta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {
    List<Pregunta> findByQuiz_IdOrderByIdAsc(Long quizId);
}
