package br.edu.ipog.tarefas.service;

public class TarefaNaoEncontradaException extends RuntimeException {

    private final long id;

    public TarefaNaoEncontradaException(long id) {
        super("Tarefa " + id + " nao encontrada");
        this.id = id;
    }

    public long getId() {
        return id;
    }
}
