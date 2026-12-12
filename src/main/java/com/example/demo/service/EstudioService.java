package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.dto.CursoDetalleResponse.UnidadConQuizzesDto;
import com.example.demo.entity.Curso;
import com.example.demo.entity.Quiz;
import com.example.demo.entity.Unidad;
import com.example.demo.exception.ApiException;
import com.example.demo.repository.CursoRepository;
import com.example.demo.repository.PreguntaRepository;
import com.example.demo.repository.QuizRepository;
import com.example.demo.repository.UnidadRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EstudioService {

    private final CursoRepository cursoRepository;
    private final UnidadRepository unidadRepository;
    private final QuizRepository quizRepository;
    private final PreguntaRepository preguntaRepository;

    public EstudioService(
            CursoRepository cursoRepository,
            UnidadRepository unidadRepository,
            QuizRepository quizRepository,
            PreguntaRepository preguntaRepository) {
        this.cursoRepository = cursoRepository;
        this.unidadRepository = unidadRepository;
        this.quizRepository = quizRepository;
        this.preguntaRepository = preguntaRepository;
    }

    @Transactional(readOnly = true)
    public List<CursoDto> listarCursos() {
        return cursoRepository.findAll().stream()
                .map(CursoDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CursoDetalleResponse obtenerCursoDetalle(Long cursoId) {
        Curso curso = cursoRepository.findById(cursoId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Curso no encontrado"));

        List<Unidad> unidades = unidadRepository.findByCurso_IdOrderByIdAsc(cursoId);
        List<Long> unidadIds = unidades.stream().map(Unidad::getId).toList();

        Map<Long, List<QuizDto>> quizzesPorUnidad = unidadIds.isEmpty()
                ? Map.of()
                : quizRepository.findByUnidad_IdInOrderByIdAsc(unidadIds).stream()
                        .map(QuizDto::from)
                        .collect(Collectors.groupingBy(QuizDto::unidadId));

        List<UnidadConQuizzesDto> unidadesDto = unidades.stream()
                .map(unidad -> new UnidadConQuizzesDto(
                        UnidadDto.from(unidad),
                        quizzesPorUnidad.getOrDefault(unidad.getId(), List.of())
                ))
                .toList();

        return new CursoDetalleResponse(CursoDto.from(curso), unidadesDto);
    }

    @Transactional(readOnly = true)
    public QuizPreguntasResponse obtenerPreguntasPorQuiz(Long quizId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Quiz no encontrado"));

        List<PreguntaDto> preguntas = preguntaRepository.findByQuiz_IdOrderByIdAsc(quizId).stream()
                .map(PreguntaDto::from)
                .toList();

        return new QuizPreguntasResponse(QuizDto.from(quiz), preguntas);
    }

    @Transactional
    public CursoDto crearCurso(CursoRequest request) {
        Curso curso = cursoRepository.save(new Curso(request.nombre(), request.descripcion()));
        return CursoDto.from(curso);
    }

    @Transactional
    public CursoDto actualizarCurso(Long cursoId, CursoRequest request) {
        Curso curso = cursoRepository.findById(cursoId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Curso no encontrado"));

        curso.setNombre(request.nombre());
        curso.setDescripcion(request.descripcion());
        return CursoDto.from(cursoRepository.save(curso));
    }

    @Transactional
    public void eliminarCurso(Long cursoId) {
        Curso curso = cursoRepository.findById(cursoId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Curso no encontrado"));

        if (unidadRepository.existsByCurso_Id(cursoId)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar un curso que tiene unidades asociadas");
        }

        cursoRepository.delete(curso);
    }
}
