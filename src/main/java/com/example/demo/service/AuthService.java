package com.example.demo.service;

import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.dto.ResetPasswordRequest;
import com.example.demo.dto.UsuarioDto;
import com.example.demo.entity.Usuario;
import com.example.demo.exception.ApiException;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private static final String ALLOWED_EMAIL_DOMAIN = "@carabineros.cl";
    private static final String INVALID_CREDENTIALS_MSG = "Correo o contraseña incorrectos";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String nombres = validateName(request.nombres(), "nombres");
        String apellidos = validateName(request.apellidos(), "apellidos");
        String email = normalizeAndValidateEmail(request.email());
        validatePassword(request.password());

        if (usuarioRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe un usuario registrado con ese correo electrónico");
        }

        String passwordHash = passwordEncoder.encode(request.password());
        Usuario usuario = usuarioRepository.save(new Usuario(nombres, apellidos, email, passwordHash));
        String token = jwtService.generateToken(usuario);
        return new AuthResponse(token, UsuarioDto.from(usuario));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, INVALID_CREDENTIALS_MSG));

        if (!passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, INVALID_CREDENTIALS_MSG);
        }

        String token = jwtService.generateToken(usuario);
        return new AuthResponse(token, UsuarioDto.from(usuario));
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        String email = normalizeAndValidateEmail(request.email());
        validatePassword(request.newPassword());

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe un usuario registrado con ese correo electrónico"));

        usuario.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        usuarioRepository.save(usuario);
    }

    private static String validateName(String value, String fieldName) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.length() < 3) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El campo " + fieldName + " debe tener al menos 3 caracteres");
        }
        return trimmed;
    }

    private static String normalizeAndValidateEmail(String rawEmail) {
        String normalized = rawEmail == null ? "" : rawEmail.trim().toLowerCase(Locale.ROOT);
        if (!normalized.endsWith(ALLOWED_EMAIL_DOMAIN) || normalized.length() <= ALLOWED_EMAIL_DOMAIN.length()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El correo electrónico debe pertenecer al dominio @carabineros.cl");
        }
        return normalized;
    }

    private static void validatePassword(String password) {
        if (password == null || password.length() < 6) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña debe tener al menos 6 caracteres");
        }
        boolean hasUppercase = password.chars().anyMatch(Character::isUpperCase);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        if (!hasUppercase || !hasDigit) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña debe contener al menos 1 letra mayúscula y 1 dígito");
        }
    }
}
