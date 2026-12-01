package br.edu.ipog.tarefas.repository;

import br.edu.ipog.tarefas.domain.Tarefa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TarefaRepository extends JpaRepository<Tarefa, Long> {
}
