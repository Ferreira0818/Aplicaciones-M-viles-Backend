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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

    @Test
    void guardarYListarResultadosQuiz() throws Exception {
        // Sin token -> 401
        mockMvc.perform(get("/api/resultados"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/resultados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "quizId": 1,
                                  "aciertos": 1,
                                  "totalPreguntas": 2
                                }
                                """))
                .andExpect(status().isUnauthorized());

        // Registrar usuario 1
        MvcResult reg1 = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombres": "Carlos Alberto",
                                  "apellidos": "Muñoz Silva",
                                  "email": "carlos.munoz@carabineros.cl",
                                  "password": "ClaveSegura1"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String token1 = (String) JsonParserFactory.getJsonParser()
                .parseMap(reg1.getResponse().getContentAsString())
                .get("token");

        // Validación: aciertos > totalPreguntas -> 400
        mockMvc.perform(post("/api/resultados")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "quizId": 1,
                                  "aciertos": 5,
                                  "totalPreguntas": 2
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());

        // Validación: quiz inexistente -> 404
        mockMvc.perform(post("/api/resultados")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "quizId": 9999,
                                  "aciertos": 1,
                                  "totalPreguntas": 2
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());

        // Guardar resultado con fecha explícita (ej. intento más antiguo)
        mockMvc.perform(post("/api/resultados")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "quizId": 1,
                                  "aciertos": 1,
                                  "totalPreguntas": 2,
                                  "fecha": 1700000000000
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.quizId").value(1))
                .andExpect(jsonPath("$.tituloQuiz").isNotEmpty())
                .andExpect(jsonPath("$.aciertos").value(1))
                .andExpect(jsonPath("$.totalPreguntas").value(2))
                .andExpect(jsonPath("$.porcentaje").value(50))
                .andExpect(jsonPath("$.fecha").value(1700000000000L));

        // Guardar segundo resultado sin fecha (toma timestamp actual, más reciente)
        mockMvc.perform(post("/api/resultados")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "quizId": 1,
                                  "aciertos": 2,
                                  "totalPreguntas": 2
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.porcentaje").value(100))
                .andExpect(jsonPath("$.fecha").value(greaterThan(1700000000000L)));

        // Listar resultados ordenados por fecha descendente
        mockMvc.perform(get("/api/resultados")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].porcentaje").value(100))
                .andExpect(jsonPath("$[1].porcentaje").value(50));

        // Registrar usuario 2 y verificar aislamiento de historial
        MvcResult reg2 = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombres": "Ana María",
                                  "apellidos": "Torres Vega",
                                  "email": "ana.torres@carabineros.cl",
                                  "password": "ClaveSegura1"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String token2 = (String) JsonParserFactory.getJsonParser()
                .parseMap(reg2.getResponse().getContentAsString())
                .get("token");

        mockMvc.perform(get("/api/resultados")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void healthcheckPublico() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.timestamp").isNumber());

        mockMvc.perform(head("/api/health"))
                .andExpect(status().isOk());
    }

    @Test
    void resetPasswordValidacionesYCambioExitoso() throws Exception {
        // Dominio inválido -> 400
        mockMvc.perform(post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "usuario@gmail.com",
                                  "newPassword": "NuevaClave1"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());

        // Contraseña sin mayúscula ni dígito -> 400
        mockMvc.perform(post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "no.existe@carabineros.cl",
                                  "newPassword": "debil"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());

        // Usuario no registrado -> 404
        mockMvc.perform(post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "no.existe@carabineros.cl",
                                  "newPassword": "NuevaClave1"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());

        // Registrar usuario para probar cambio de contraseña
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombres": "Pedro Luis",
                                  "apellidos": "Muñoz Castro",
                                  "email": "pedro.munoz@carabineros.cl",
                                  "password": "ClaveOriginal1"
                                }
                                """))
                .andExpect(status().isCreated());

        // Cambiar contraseña con normalización de correo -> 200
        mockMvc.perform(post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "  PEDRO.MUNOZ@CARABINEROS.CL ",
                                  "newPassword": "ClaveNueva2"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Contraseña actualizada correctamente"));

        // Login con contraseña antigua -> 401
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "pedro.munoz@carabineros.cl",
                                  "password": "ClaveOriginal1"
                                }
                                """))
                .andExpect(status().isUnauthorized());

        // Login con nueva contraseña -> 200 y JWT válido
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "pedro.munoz@carabineros.cl",
                                  "password": "ClaveNueva2"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void crudCursosCompleto() throws Exception {
        // Sin token -> 401
        mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Derecho Constitucional",
                                  "descripcion": "Principios fundamentales y garantías constitucionales."
                                }
                                """))
                .andExpect(status().isUnauthorized());

        // Registrar usuario para obtener token
        MvcResult reg = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombres": "Laura Elena",
                                  "apellidos": "Vargas Silva",
                                  "email": "laura.vargas@carabineros.cl",
                                  "password": "ClaveSegura1"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String token = (String) JsonParserFactory.getJsonParser()
                .parseMap(reg.getResponse().getContentAsString())
                .get("token");

        // Crear curso con datos inválidos -> 400
        mockMvc.perform(post("/api/cursos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "  Ab  ",
                                  "descripcion": "Corta"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());

        // CREATE -> 201
        MvcResult createResult = mockMvc.perform(post("/api/cursos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "  Derecho Constitucional  ",
                                  "descripcion": "  Principios fundamentales y garantías constitucionales en Chile. "
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("Derecho Constitucional"))
                .andExpect(jsonPath("$.descripcion").value("Principios fundamentales y garantías constitucionales en Chile."))
                .andReturn();

        Number creadoIdNum = (Number) JsonParserFactory.getJsonParser()
                .parseMap(createResult.getResponse().getContentAsString())
                .get("id");
        long cursoId = creadoIdNum.longValue();

        // READ -> 200
        mockMvc.perform(get("/api/cursos/" + cursoId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.curso.id").value(cursoId))
                .andExpect(jsonPath("$.curso.nombre").value("Derecho Constitucional"))
                .andExpect(jsonPath("$.unidades", hasSize(0)));

        // UPDATE -> 200
        mockMvc.perform(put("/api/cursos/" + cursoId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Derecho Constitucional Aplicado",
                                  "descripcion": "Garantías constitucionales y función policial."
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(cursoId))
                .andExpect(jsonPath("$.nombre").value("Derecho Constitucional Aplicado"))
                .andExpect(jsonPath("$.descripcion").value("Garantías constitucionales y función policial."));

        // UPDATE curso inexistente -> 404
        mockMvc.perform(put("/api/cursos/99999")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Curso Inexistente",
                                  "descripcion": "Descripción válida de prueba."
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());

        // DELETE curso con unidades asociadas -> 409 Conflict
        mockMvc.perform(delete("/api/cursos/1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").exists());

        // DELETE curso creado sin unidades -> 204 No Content
        mockMvc.perform(delete("/api/cursos/" + cursoId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isNoContent());

        // READ tras eliminar -> 404
        mockMvc.perform(get("/api/cursos/" + cursoId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isNotFound());

        // DELETE curso inexistente -> 404
        mockMvc.perform(delete("/api/cursos/" + cursoId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void crudUsuariosCompleto() throws Exception {
        // Sin token -> 401
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isUnauthorized());

        // Registrar usuario operador para obtener token
        MvcResult reg = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombres": "Admin Prueba",
                                  "apellidos": "Sistema Central",
                                  "email": "admin.prueba@carabineros.cl",
                                  "password": "ClaveSegura1"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String token = (String) JsonParserFactory.getJsonParser()
                .parseMap(reg.getResponse().getContentAsString())
                .get("token");

        // CREATE con dominio inválido -> 400
        mockMvc.perform(post("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombres": "Diego",
                                  "apellidos": "Fuentes",
                                  "email": "diego@gmail.com",
                                  "password": "ClaveSegura1"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());

        // CREATE válido -> 201
        MvcResult createResult = mockMvc.perform(post("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombres": "  Diego Andrés  ",
                                  "apellidos": "  Fuentes Lagos ",
                                  "email": "  DIEGO.FUENTES@CARABINEROS.CL ",
                                  "password": "ClaveInicial1"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombres").value("Diego Andrés"))
                .andExpect(jsonPath("$.apellidos").value("Fuentes Lagos"))
                .andExpect(jsonPath("$.email").value("diego.fuentes@carabineros.cl"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andReturn();

        long usuarioId = ((Number) JsonParserFactory.getJsonParser()
                .parseMap(createResult.getResponse().getContentAsString())
                .get("id")).longValue();

        // CREATE duplicado -> 409
        mockMvc.perform(post("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombres": "Otro Nombre",
                                  "apellidos": "Otro Apellido",
                                  "email": "diego.fuentes@carabineros.cl",
                                  "password": "ClaveInicial1"
                                }
                                """))
                .andExpect(status().isConflict());

        // READ lista -> 200
        mockMvc.perform(get("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(greaterThan(1)));

        // READ detalle -> 200
        mockMvc.perform(get("/api/usuarios/" + usuarioId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(usuarioId))
                .andExpect(jsonPath("$.email").value("diego.fuentes@carabineros.cl"));

        // UPDATE sin cambiar contraseña -> 200
        mockMvc.perform(put("/api/usuarios/" + usuarioId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombres": "Diego Actualizado",
                                  "apellidos": "Fuentes Morales",
                                  "email": "diego.fuentes@carabineros.cl"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombres").value("Diego Actualizado"))
                .andExpect(jsonPath("$.apellidos").value("Fuentes Morales"));

        // UPDATE con correo ya usado por otro usuario -> 409
        mockMvc.perform(put("/api/usuarios/" + usuarioId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombres": "Diego Actualizado",
                                  "apellidos": "Fuentes Morales",
                                  "email": "admin.prueba@carabineros.cl"
                                }
                                """))
                .andExpect(status().isConflict());

        // UPDATE cambiando contraseña -> 200 y el login funciona con la nueva clave
        mockMvc.perform(put("/api/usuarios/" + usuarioId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombres": "Diego Actualizado",
                                  "apellidos": "Fuentes Morales",
                                  "email": "diego.nuevo@carabineros.cl",
                                  "password": "ClaveActualizada2"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("diego.nuevo@carabineros.cl"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "diego.nuevo@carabineros.cl",
                                  "password": "ClaveActualizada2"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());

        // DELETE -> 204
        mockMvc.perform(delete("/api/usuarios/" + usuarioId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isNoContent());

        // READ tras eliminar -> 404
        mockMvc.perform(get("/api/usuarios/" + usuarioId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isNotFound());
    }
}
