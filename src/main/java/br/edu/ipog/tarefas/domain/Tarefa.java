package br.edu.ipog.tarefas.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "tarefas")
public class Tarefa {

    public static final int TITULO_MAX = 100;
    public static final int DESCRICAO_MAX = 500;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = TITULO_MAX)
    private String titulo;

    @Column(length = DESCRICAO_MAX)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusTarefa status;

    @Column(nullable = false, updatable = false)
    private Instant dataCriacao;

    @Column(nullable = false)
    private Instant dataAtualizacao;

    protected Tarefa() {
    }

    public Tarefa(String titulo, String descricao, StatusTarefa status, Instant agora) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.status = status;
        this.dataCriacao = agora;
        this.dataAtualizacao = agora;
    }

    public void substituir(String titulo, String descricao, StatusTarefa status, Instant agora) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.status = status;
        this.dataAtualizacao = agora;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public StatusTarefa getStatus() {
        return status;
    }

    public Instant getDataCriacao() {
        return dataCriacao;
    }

    public Instant getDataAtualizacao() {
        return dataAtualizacao;
    }
}
