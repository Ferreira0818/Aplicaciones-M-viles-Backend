package com.example.demo.dto;

import com.example.demo.entity.Curso;

public record CursoDto(Long id, String nombre, String descripcion) {
    public static CursoDto from(Curso curso) {
        return new CursoDto(curso.getId(), curso.getNombre(), curso.getDescripcion());
    }
}
