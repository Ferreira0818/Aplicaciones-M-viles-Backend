package com.example.demo.service;

import com.example.demo.dto.RegisterRequest;
import com.example.demo.dto.UpdateUsuarioRequest;
import com.example.demo.dto.UsuarioDto;
import com.example.demo.entity.Usuario;
import com.example.demo.exception.ApiException;
import com.example.demo.repository.ResultadoQuizRepository;
import com.example.demo.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final ResultadoQuizRepository resultadoQuizRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            ResultadoQuizRepository resultadoQuizRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.resultadoQuizRepository = resultadoQuizRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioDto> listarUsuarios() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioDto obtenerUsuario(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        return UsuarioDto.from(usuario);
    }

    @Transactional
    public UsuarioDto crearUsuario(RegisterRequest request) {
        String nombres = AuthService.validateName(request.nombres(), "nombres");
        String apellidos = AuthService.validateName(request.apellidos(), "apellidos");
        String email = AuthService.normalizeAndValidateEmail(request.email());
        AuthService.validatePassword(request.password());

        if (usuarioRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe un usuario registrado con ese correo electrónico");
        }

        String passwordHash = passwordEncoder.encode(request.password());
        Usuario usuario = usuarioRepository.save(new Usuario(nombres, apellidos, email, passwordHash));
        return UsuarioDto.from(usuario);
    }

    @Transactional
    public UsuarioDto actualizarUsuario(Long usuarioId, UpdateUsuarioRequest request) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        String nombres = AuthService.validateName(request.nombres(), "nombres");
        String apellidos = AuthService.validateName(request.apellidos(), "apellidos");
        String email = AuthService.normalizeAndValidateEmail(request.email());

        if (!usuario.getEmail().equals(email) && usuarioRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe un usuario registrado con ese correo electrónico");
        }

        usuario.setNombres(nombres);
        usuario.setApellidos(apellidos);
        usuario.setEmail(email);

        if (request.password() != null && !request.password().isBlank()) {
            AuthService.validatePassword(request.password());
            usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        }

        return UsuarioDto.from(usuarioRepository.save(usuario));
    }

    @Transactional
    public void eliminarUsuario(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        resultadoQuizRepository.deleteByUsuario_Id(usuarioId);
        usuarioRepository.delete(usuario);
    }
}
