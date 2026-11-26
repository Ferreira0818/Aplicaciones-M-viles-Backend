package com.example.demo.config;

import com.example.demo.entity.Curso;
import com.example.demo.entity.Pregunta;
import com.example.demo.entity.Quiz;
import com.example.demo.entity.Unidad;
import com.example.demo.repository.CursoRepository;
import com.example.demo.repository.PreguntaRepository;
import com.example.demo.repository.QuizRepository;
import com.example.demo.repository.UnidadRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Carga datos iniciales de estudio jurídico en H2 cuando la base de datos está vacía.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final CursoRepository cursoRepository;
    private final UnidadRepository unidadRepository;
    private final QuizRepository quizRepository;
    private final PreguntaRepository preguntaRepository;

    public DataInitializer(
            CursoRepository cursoRepository,
            UnidadRepository unidadRepository,
            QuizRepository quizRepository,
            PreguntaRepository preguntaRepository) {
        this.cursoRepository = cursoRepository;
        this.unidadRepository = unidadRepository;
        this.quizRepository = quizRepository;
        this.preguntaRepository = preguntaRepository;
    }

    @Override
    public void run(String... args) {
        if (cursoRepository.count() > 0) {
            return;
        }

        Curso derechoProcesal = cursoRepository.save(new Curso(
                "Derecho Procesal Penal",
                "Fundamentos del Código Procesal Penal aplicables a la función policial en Chile."
        ));

        Curso leyOrganica = cursoRepository.save(new Curso(
                "Ley Orgánica Constitucional de Carabineros",
                "Marco normativo institucional, deberes, facultades y estatuto del personal."
        ));

        Unidad uDetencion = unidadRepository.save(new Unidad(derechoProcesal, "Detención y Flagrancia"));
        Unidad uControl = unidadRepository.save(new Unidad(derechoProcesal, "Control de Identidad"));
        Unidad uMarco = unidadRepository.save(new Unidad(leyOrganica, "Misión y Principios Institucionales"));

        Quiz qFlagrancia = quizRepository.save(new Quiz(uDetencion, "Hipótesis de Flagrancia (Art. 130 CPP)"));
        Quiz qControlPreventivo = quizRepository.save(new Quiz(uControl, "Control de Identidad Investigativo y Preventivo"));
        Quiz qMision = quizRepository.save(new Quiz(uMarco, "Rol Constitucional de Carabineros"));

        preguntaRepository.saveAll(List.of(
                new Pregunta(
                        qFlagrancia,
                        "¿Cuál es el plazo máximo legal desde la comisión de un delito para considerar que existe flagrancia por haber sido encontrado con objetos o señales del delito?",
                        "6 horas",
                        "12 horas",
                        "24 horas",
                        "48 horas",
                        1,
                        "El artículo 130 letra d) y e) del Código Procesal Penal establece un tiempo inmediato de hasta 12 horas desde la comisión del hecho."
                ),
                new Pregunta(
                        qFlagrancia,
                        "Ante una detención por flagrancia, ¿en qué momento debe informarse al detenido sobre el motivo de su detención y sus derechos?",
                        "Solo al llegar a la unidad policial",
                        "Únicamente ante el Juez de Garantía",
                        "En el mismo acto de la detención",
                        "Dentro de las 24 horas siguientes",
                        2,
                        "El artículo 135 del Código Procesal Penal ordena informar al detenido en el acto de la detención el motivo de esta y los derechos establecidos en el artículo 93."
                ),
                new Pregunta(
                        qControlPreventivo,
                        "Según el artículo 85 del Código Procesal Penal, ¿qué requisito habilita el control de identidad investigativo?",
                        "Cualquier sospecha subjetiva sin antecedentes",
                        "La existencia de un indicio de que la persona hubiere cometido o intentado cometer un crimen, simple delito o falta",
                        "Orden verbal de un superior jerárquico sin indicios",
                        "Únicamente encontrarse en horario nocturno",
                        1,
                        "El artículo 85 del Código Procesal Penal exige que exista al menos un indicio objetivo en los casos que la norma enumera."
                ),
                new Pregunta(
                        qMision,
                        "De acuerdo con la Ley N° 18.961 Orgánica Constitucional de Carabineros, ¿cuál es la finalidad esencial de la institución?",
                        "Ejercer jurisdicción penal en primera instancia",
                        "Dar eficacia al derecho, garantizar el orden público y la seguridad pública interior",
                        "Administrar los recintos penitenciarios del país",
                        "Dictar reglamentos municipales de tránsito",
                        1,
                        "El artículo 1° de la Ley N° 18.961 señala que Carabineros existe para dar eficacia al derecho y garantizar el orden y la seguridad pública interior."
                )
        ));
    }
}
