# Quiz Carabineros — Backend API

API REST desarrollada en **Java 21** y **Spring Boot 4** para la aplicación móvil **Quiz Carabineros**. Gestiona la autenticación con tokens JWT, el catálogo de estudio (cursos, unidades, quizzes y preguntas con justificación legal) y la persistencia del historial de puntajes de cada usuario.

---

## Funcionalidades Principales

- **Autenticación y Seguridad (`JWT` + `BCrypt`)**:
  - Registro e inicio de sesión con validación de dominio institucional obligatorio (`@carabineros.cl`), longitud mínima de nombres/apellidos y complejidad de contraseña (mínimo 6 caracteres, una mayúscula y un dígito).
  - Sesión *stateless* mediante tokens JWT firmados con `HMAC-SHA256` (expiración de 24 horas).
  - Contraseñas encriptadas con `BCryptPasswordEncoder`.
- **Contenido de Estudio**:
  - Consulta de cursos, detalle de curso con unidades y quizzes agrupados, y preguntas por quiz con sus 4 alternativas, índice correcto y justificación legal.
  - Precarga automática de datos iniciales mediante `DataInitializer` cuando la base de datos está vacía.
- **Persistencia de Puntajes**:
  - Registro de intentos de quiz asociados al usuario autenticado (con soporte para timestamp explícito pensado para sincronización offline desde la app móvil).
  - Consulta del historial personal ordenado por fecha descendente, incluyendo porcentaje calculado y título del quiz.
- **Monitoreo**:
  - Endpoint público de *healthcheck* (`GET` / `HEAD /api/health`) para monitoreo de disponibilidad con **UptimeRobot**.

---

## Stack Tecnológico

- **Lenguaje**: Java 21
- **Framework**: Spring Boot `4.1.3` (Spring Web, Spring Data JPA, Spring Security, Bean Validation)
- **Build**: Gradle (Kotlin DSL)
- **Bases de datos**:
  - **Producción**: PostgreSQL serverless en **Neon** (`org.postgresql:postgresql`, SSL requerido).
  - **Desarrollo local y tests**: H2 en memoria (`com.h2database:h2`).
- **Infraestructura y Despliegue**:
  - **Docker** (build *multi-stage* con `eclipse-temurin:21-jdk` y runtime `eclipse-temurin:21-jre`).
  - **Render** (Web Service con despliegue automático desde `main`).
  - **UptimeRobot** (monitoreo periódico en `/api/health`).
- **Testing**: JUnit 5, Spring Boot Test, Spring Security Test y `MockMvc`.

---

## Endpoints de la API

### Públicos (sin token)

| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Registra un usuario `@carabineros.cl` y devuelve su JWT. |
| `POST` | `/api/auth/login` | Valida credenciales y devuelve su JWT. |
| `POST` | `/api/auth/reset-password` | Actualiza la contraseña de un usuario `@carabineros.cl` registrado. |
| `GET` / `HEAD` | `/api/health` | Healthcheck del servicio (`{"status":"UP","timestamp":...}`). |

### Protegidos (`Authorization: Bearer <token>`)

| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/cursos` | Lista todos los cursos disponibles. |
| `GET` | `/api/cursos/{cursoId}` | Devuelve un curso con sus unidades y quizzes asociados. |
| `POST` | `/api/cursos` | Crea un nuevo curso. |
| `PUT` | `/api/cursos/{cursoId}` | Actualiza el nombre y descripción de un curso existente. |
| `DELETE` | `/api/cursos/{cursoId}` | Elimina un curso (si no tiene unidades asociadas). |
| `GET` | `/api/quizzes/{quizId}/preguntas` | Devuelve el quiz y sus preguntas ordenadas por ID. |
| `POST` | `/api/resultados` | Guarda el puntaje de un intento del usuario autenticado. |
| `GET` | `/api/resultados` | Lista el historial de puntajes del usuario autenticado. |
| `GET` | `/api/usuarios` | Lista todos los usuarios registrados. |
| `GET` | `/api/usuarios/{usuarioId}` | Devuelve los datos de un usuario por ID. |
| `POST` | `/api/usuarios` | Crea un nuevo usuario `@carabineros.cl`. |
| `PUT` | `/api/usuarios/{usuarioId}` | Actualiza los datos (y opcionalmente contraseña) de un usuario. |
| `DELETE` | `/api/usuarios/{usuarioId}` | Elimina un usuario y su historial de resultados asociado. |

---

## Estructura del Proyecto (`src/main/java/com/example/demo`)

```text
com.example.demo
├── DemoApplication.java
├── config
│   └── DataInitializer.java            // Precarga inicial de cursos, unidades, quizzes y preguntas
├── controller
│   ├── AuthController.java             // /api/auth/register y /api/auth/login
│   ├── EstudioController.java          // /api/cursos y /api/quizzes/{id}/preguntas
│   ├── HealthController.java           // /api/health
│   └── ResultadoQuizController.java    // /api/resultados
├── dto                                 // Records de entrada/salida y validaciones
├── entity                              // Entidades JPA (Usuario, Curso, Unidad, Quiz, Pregunta, ResultadoQuiz)
├── exception                           // ApiException y GlobalExceptionHandler
├── repository                          // Repositorios Spring Data JPA
├── security                            // SecurityConfig, JwtService y JwtAuthenticationFilter
└── service                             // AuthService, EstudioService y ResultadoQuizService
```

---

## Ejecución Local y Pruebas

### Desarrollo local (H2 en memoria)

```bash
./gradlew bootRun
```

El servidor corre en `http://localhost:8080` y la consola H2 queda disponible en `http://localhost:8080/h2-console`.

### Ejecutar tests de integración

```bash
./gradlew test
```

### Producción (Render + Neon)

El perfil `prod` (`src/main/resources/application-prod.yaml`) se activa con las siguientes variables de entorno:

- `SPRING_PROFILES_ACTIVE=prod`
- `SPRING_DATASOURCE_URL` (`jdbc:postgresql://<host-neon>/<db>?sslmode=require&channelBinding=require`)
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `JWT_SECRET`
- `PORT` (inyectada automáticamente por Render)

---

## Autores

- Christian Villalobos
- Cristian Ferreira
