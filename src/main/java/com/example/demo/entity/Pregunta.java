package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "preguntas")
public class Pregunta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String enunciado;

    @Column(name = "opcion_a", columnDefinition = "TEXT", nullable = false)
    private String opcionA;

    @Column(name = "opcion_b", columnDefinition = "TEXT", nullable = false)
    private String opcionB;

    @Column(name = "opcion_c", columnDefinition = "TEXT", nullable = false)
    private String opcionC;

    @Column(name = "opcion_d", columnDefinition = "TEXT", nullable = false)
    private String opcionD;

    @Column(name = "indice_correcto", nullable = false)
    private int indiceCorrecto;

    @Column(name = "justificacion_legal", columnDefinition = "TEXT", nullable = false)
    private String justificacionLegal;

    protected Pregunta() {
    }

    public Pregunta(Quiz quiz, String enunciado, String opcionA, String opcionB,
                    String opcionC, String opcionD, int indiceCorrecto, String justificacionLegal) {
        this.quiz = quiz;
        this.enunciado = enunciado;
        this.opcionA = opcionA;
        this.opcionB = opcionB;
        this.opcionC = opcionC;
        this.opcionD = opcionD;
        this.indiceCorrecto = indiceCorrecto;
        this.justificacionLegal = justificacionLegal;
    }

    public Long getId() {
        return id;
    }

    public Quiz getQuiz() {
        return quiz;
    }

    public void setQuiz(Quiz quiz) {
        this.quiz = quiz;
    }

    public Long getQuizId() {
        return quiz != null ? quiz.getId() : null;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public void setEnunciado(String enunciado) {
        this.enunciado = enunciado;
    }

    public String getOpcionA() {
        return opcionA;
    }

    public void setOpcionA(String opcionA) {
        this.opcionA = opcionA;
    }

    public String getOpcionB() {
        return opcionB;
    }

    public void setOpcionB(String opcionB) {
        this.opcionB = opcionB;
    }

    public String getOpcionC() {
        return opcionC;
    }

    public void setOpcionC(String opcionC) {
        this.opcionC = opcionC;
    }

    public String getOpcionD() {
        return opcionD;
    }

    public void setOpcionD(String opcionD) {
        this.opcionD = opcionD;
    }

    public int getIndiceCorrecto() {
        return indiceCorrecto;
    }

    public void setIndiceCorrecto(int indiceCorrecto) {
        this.indiceCorrecto = indiceCorrecto;
    }

    public String getJustificacionLegal() {
        return justificacionLegal;
    }

    public void setJustificacionLegal(String justificacionLegal) {
        this.justificacionLegal = justificacionLegal;
    }
}
