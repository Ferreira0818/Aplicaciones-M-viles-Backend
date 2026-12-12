package com.example.demo.repository;

import com.example.demo.entity.Unidad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UnidadRepository extends JpaRepository<Unidad, Long> {
    List<Unidad> findByCurso_IdOrderByIdAsc(Long cursoId);
    boolean existsByCurso_Id(Long cursoId);
}
