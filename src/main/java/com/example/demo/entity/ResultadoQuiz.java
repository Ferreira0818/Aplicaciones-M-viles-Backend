package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "resultados_quiz")
public class ResultadoQuiz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @Column(nullable = false)
    private int aciertos;

    @Column(name = "total_preguntas", nullable = false)
    private int totalPreguntas;

    @Column(nullable = false)
    private Long fecha;

    protected ResultadoQuiz() {
    }

    public ResultadoQuiz(Usuario usuario, Quiz quiz, int aciertos, int totalPreguntas, Long fecha) {
        this.usuario = usuario;
        this.quiz = quiz;
        this.aciertos = aciertos;
        this.totalPreguntas = totalPreguntas;
        this.fecha = fecha;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Quiz getQuiz() {
        return quiz;
    }

    public void setQuiz(Quiz quiz) {
        this.quiz = quiz;
    }

    public int getAciertos() {
        return aciertos;
    }

    public void setAciertos(int aciertos) {
        this.aciertos = aciertos;
    }

    public int getTotalPreguntas() {
        return totalPreguntas;
    }

    public void setTotalPreguntas(int totalPreguntas) {
        this.totalPreguntas = totalPreguntas;
    }

    public Long getFecha() {
        return fecha;
    }

    public void setFecha(Long fecha) {
        this.fecha = fecha;
    }
}
