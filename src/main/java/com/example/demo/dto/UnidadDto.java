package com.example.demo.dto;

import com.example.demo.entity.Unidad;

public record UnidadDto(Long id, Long cursoId, String nombre) {
    public static UnidadDto from(Unidad unidad) {
        return new UnidadDto(unidad.getId(), unidad.getCursoId(), unidad.getNombre());
    }
}
