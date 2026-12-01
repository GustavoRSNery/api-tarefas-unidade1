package br.edu.ipog.tarefas.dto;

import br.edu.ipog.tarefas.domain.StatusTarefa;
import br.edu.ipog.tarefas.domain.Tarefa;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corpo do POST. Sem status, a tarefa nasce PENDENTE. */
public record TarefaCriacaoRequest(
        @NotBlank(message = "e obrigatorio")
        @Size(max = Tarefa.TITULO_MAX, message = "deve ter no maximo {max} caracteres")
        String titulo,

        @Size(max = Tarefa.DESCRICAO_MAX, message = "deve ter no maximo {max} caracteres")
        String descricao,

        StatusTarefa status
) {
}
