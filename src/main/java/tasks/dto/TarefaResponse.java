package tasks.dto;

import tasks.domain.StatusTarefa;
import tasks.domain.Tarefa;

import java.time.Instant;

public record TarefaResponse(
        Long id,
        String titulo,
        String descricao,
        StatusTarefa status,
        Instant dataCriacao,
        Instant dataAtualizacao
) {
    public static TarefaResponse from(Tarefa tarefa) {
        return new TarefaResponse(
                tarefa.getId(),
                tarefa.getTitulo(),
                tarefa.getDescricao(),
                tarefa.getStatus(),
                tarefa.getDataCriacao(),
                tarefa.getDataAtualizacao());
    }
}
