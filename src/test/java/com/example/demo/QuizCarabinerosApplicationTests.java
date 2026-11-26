package com.example.demo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.json.JsonParserFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Map;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class QuizCarabinerosApplicationTests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    void registerValidacionesYDuplicados() throws Exception {
        // Dominio inválido
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombres": "Juan Pablo",
                                  "apellidos": "Pérez Soto",
                                  "email": "juan@gmail.com",
                                  "password": "Password1"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());

        // Nombre demasiado corto al quitar espacios
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombres": "  Ab  ",
                                  "apellidos": "Pérez Soto",
                                  "email": "ab@carabineros.cl",
                                  "password": "Password1"
                                }
                                """))
                .andExpect(status().isBadRequest());

        // Contraseña sin dígito
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombres": "Juan Pablo",
                                  "apellidos": "Pérez Soto",
                                  "email": "juan.perez@carabineros.cl",
                                  "password": "PasswordSinNumero"
                                }
                                """))
                .andExpect(status().isBadRequest());

        // Registro exitoso con normalización de correo
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombres": "  Juan Pablo  ",
                                  "apellidos": "  Pérez Soto ",
                                  "email": "  JUAN.PEREZ@CARABINEROS.CL ",
                                  "password": "Password1"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.usuario.nombres").value("Juan Pablo"))
                .andExpect(jsonPath("$.usuario.apellidos").value("Pérez Soto"))
                .andExpect(jsonPath("$.usuario.email").value("juan.perez@carabineros.cl"));

        // Correo duplicado -> 409 Conflict
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombres": "Otro Usuario",
                                  "apellidos": "Apellido",
                                  "email": "juan.perez@carabineros.cl",
                                  "password": "Password1"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void loginYAccesoContenidoProtegido() throws Exception {
        // Sin token -> 401
        mockMvc.perform(get("/api/cursos"))
                .andExpect(status().isUnauthorized());

        // Registrar usuario para prueba de login
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombres": "María José",
                                  "apellidos": "Rojas Díaz",
                                  "email": "maria.rojas@carabineros.cl",
                                  "password": "ClaveSegura1"
                                }
                                """))
                .andExpect(status().isCreated());

        // Login con contraseña incorrecta -> 401
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "maria.rojas@carabineros.cl",
                                  "password": "Incorrecta1"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Correo o contraseña incorrectos"));

        // Login exitoso
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "MARIA.ROJAS@carabineros.cl",
                                  "password": "ClaveSegura1"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        Map<String, Object> body = JsonParserFactory.getJsonParser()
                .parseMap(loginResult.getResponse().getContentAsString());
        String token = (String) body.get("token");

        // Listar cursos con token
        mockMvc.perform(get("/api/cursos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThan(0))));

        // Detalle del curso 1
        mockMvc.perform(get("/api/cursos/1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.curso.id").value(1))
                .andExpect(jsonPath("$.unidades", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.unidades[0].quizzes", hasSize(greaterThan(0))));

        // Preguntas del quiz 1 (opciones como lista de 4 strings)
        mockMvc.perform(get("/api/quizzes/1/preguntas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quiz.id").value(1))
                .andExpect(jsonPath("$.preguntas", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.preguntas[0].opciones", hasSize(4)))
                .andExpect(jsonPath("$.preguntas[0].justificacionLegal").isNotEmpty());
    }
}
