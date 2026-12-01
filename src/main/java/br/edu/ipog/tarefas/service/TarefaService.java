package br.edu.ipog.tarefas.service;

import br.edu.ipog.tarefas.domain.StatusTarefa;
import br.edu.ipog.tarefas.domain.Tarefa;
import br.edu.ipog.tarefas.dto.TarefaAtualizacaoRequest;
import br.edu.ipog.tarefas.dto.TarefaCriacaoRequest;
import br.edu.ipog.tarefas.dto.TarefaResponse;
import br.edu.ipog.tarefas.repository.TarefaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
public class TarefaService {

    private final TarefaRepository repository;
    private final Clock clock;

    public TarefaService(TarefaRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<TarefaResponse> listar() {
        return repository.findAll(Sort.by("id")).stream()
                .map(TarefaResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TarefaResponse buscar(long id) {
        return TarefaResponse.from(carregar(id));
    }

    @Transactional
    public TarefaResponse criar(TarefaCriacaoRequest request) {
        StatusTarefa status = request.status() != null ? request.status() : StatusTarefa.PENDENTE;
        Tarefa tarefa = new Tarefa(request.titulo().strip(), request.descricao(), status, Instant.now(clock));
        return TarefaResponse.from(repository.save(tarefa));
    }

    @Transactional
    public TarefaResponse atualizar(long id, TarefaAtualizacaoRequest request) {
        Tarefa tarefa = carregar(id);
        tarefa.substituir(request.titulo().strip(), request.descricao(), request.status(), Instant.now(clock));
        return TarefaResponse.from(tarefa);
    }

    @Transactional
    public void excluir(long id) {
        repository.delete(carregar(id));
    }

    private Tarefa carregar(long id) {
        return repository.findById(id).orElseThrow(() -> new TarefaNaoEncontradaException(id));
    }
}
