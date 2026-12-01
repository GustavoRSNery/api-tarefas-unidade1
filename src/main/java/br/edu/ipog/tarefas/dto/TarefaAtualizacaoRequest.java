package br.edu.ipog.tarefas.dto;

import br.edu.ipog.tarefas.domain.StatusTarefa;
import br.edu.ipog.tarefas.domain.Tarefa;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Corpo do PUT: substituicao total, entao descricao ausente apaga a descricao atual. */
public record TarefaAtualizacaoRequest(
        @NotBlank(message = "e obrigatorio")
        @Size(max = Tarefa.TITULO_MAX, message = "deve ter no maximo {max} caracteres")
        String titulo,

        @Size(max = Tarefa.DESCRICAO_MAX, message = "deve ter no maximo {max} caracteres")
        String descricao,

        @NotNull(message = "e obrigatorio")
        StatusTarefa status
) {
}
