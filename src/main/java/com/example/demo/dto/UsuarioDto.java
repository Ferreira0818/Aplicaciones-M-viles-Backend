package com.example.demo.dto;

import com.example.demo.entity.Usuario;

public record UsuarioDto(Long id, String nombres, String apellidos, String email) {
    public static UsuarioDto from(Usuario usuario) {
        return new UsuarioDto(
                usuario.getId(),
                usuario.getNombres(),
                usuario.getApellidos(),
                usuario.getEmail()
        );
    }
}
