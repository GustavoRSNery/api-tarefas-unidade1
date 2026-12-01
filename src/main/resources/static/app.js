const API = 'api/tarefas';

const form = document.getElementById('form-tarefa');
const campoId = document.getElementById('tarefa-id');
const campoTitulo = document.getElementById('titulo');
const campoDescricao = document.getElementById('descricao');
const campoStatus = document.getElementById('status');
const formTitulo = document.getElementById('form-titulo');
const btnSalvar = document.getElementById('btn-salvar');
const btnCancelar = document.getElementById('btn-cancelar');
const mensagem = document.getElementById('mensagem');
const tabela = document.getElementById('tabela');
const linhas = document.getElementById('linhas');
const vazio = document.getElementById('vazio');

const ROTULOS_STATUS = { PENDENTE: 'Pendente', EM_ANDAMENTO: 'Em andamento', CONCLUIDA: 'Concluida' };

async function requisitar(metodo, url, corpo) {
  const opcoes = { method: metodo, headers: { Accept: 'application/json' } };
  if (corpo !== undefined) {
    opcoes.headers['Content-Type'] = 'application/json';
    opcoes.body = JSON.stringify(corpo);
  }
  const resposta = await fetch(url, opcoes);
  const texto = await resposta.text();
  const dados = texto ? JSON.parse(texto) : null;
  if (!resposta.ok) {
    throw dados ?? { title: 'Erro', detail: `HTTP ${resposta.status}` };
  }
  return { status: resposta.status, dados };
}

function mostrarMensagem(texto, tipo) {
  mensagem.textContent = texto;
  mensagem.className = `mensagem ${tipo}`;
  mensagem.hidden = false;
}

function mostrarErro(problema) {
  const partes = [problema.detail || problema.title || 'Erro inesperado'];
  if (problema.campos) {
    for (const [campo, erro] of Object.entries(problema.campos)) {
      partes.push(`${campo}: ${erro}`);
    }
  }
  mostrarMensagem(partes.join(' | '), 'erro');
}

function formatarData(iso) {
  return iso ? new Date(iso).toLocaleString('pt-BR') : '';
}

function celula(texto) {
  const td = document.createElement('td');
  td.textContent = texto ?? '';
  return td;
}

function botao(texto, classe, acao) {
  const b = document.createElement('button');
  b.type = 'button';
  b.textContent = texto;
  b.className = classe;
  b.addEventListener('click', acao);
  return b;
}

function renderizar(tarefas) {
  linhas.replaceChildren();
  vazio.hidden = tarefas.length > 0;
  tabela.hidden = tarefas.length === 0;

  for (const tarefa of tarefas) {
    const tr = document.createElement('tr');
    tr.append(
      celula(tarefa.id),
      celula(tarefa.titulo),
      celula(tarefa.descricao),
      celula(ROTULOS_STATUS[tarefa.status] ?? tarefa.status),
      celula(formatarData(tarefa.dataAtualizacao)),
    );
    const acoes = document.createElement('td');
    acoes.className = 'acoes-linha';
    acoes.append(
      botao('Editar', 'secundario', () => editar(tarefa)),
      botao('Excluir', 'perigo', () => excluir(tarefa)),
    );
    tr.append(acoes);
    linhas.append(tr);
  }
}

async function carregar() {
  try {
    const { dados } = await requisitar('GET', API);
    renderizar(dados);
  } catch (problema) {
    mostrarErro(problema);
  }
}

function editar(tarefa) {
  campoId.value = tarefa.id;
  campoTitulo.value = tarefa.titulo;
  campoDescricao.value = tarefa.descricao ?? '';
  campoStatus.value = tarefa.status;
  formTitulo.textContent = `Editando tarefa #${tarefa.id}`;
  btnSalvar.textContent = 'Salvar';
  btnCancelar.hidden = false;
  campoTitulo.focus();
}

function limparFormulario() {
  form.reset();
  campoId.value = '';
  formTitulo.textContent = 'Nova tarefa';
  btnSalvar.textContent = 'Criar';
  btnCancelar.hidden = true;
}

async function excluir(tarefa) {
  try {
    await requisitar('DELETE', `${API}/${tarefa.id}`);
    mostrarMensagem(`Tarefa #${tarefa.id} excluida (HTTP 204).`, 'sucesso');
    if (campoId.value === String(tarefa.id)) limparFormulario();
    await carregar();
  } catch (problema) {
    mostrarErro(problema);
  }
}

form.addEventListener('submit', async (evento) => {
  evento.preventDefault();
  const descricao = campoDescricao.value.trim();
  const corpo = {
    titulo: campoTitulo.value,
    descricao: descricao === '' ? null : descricao,
    status: campoStatus.value,
  };
  const id = campoId.value;

  try {
    if (id) {
      await requisitar('PUT', `${API}/${id}`, corpo);
      mostrarMensagem(`Tarefa #${id} atualizada (HTTP 200).`, 'sucesso');
    } else {
      const { dados } = await requisitar('POST', API, corpo);
      mostrarMensagem(`Tarefa #${dados.id} criada (HTTP 201).`, 'sucesso');
    }
    limparFormulario();
    await carregar();
  } catch (problema) {
    mostrarErro(problema);
  }
});

btnCancelar.addEventListener('click', limparFormulario);
document.getElementById('btn-atualizar').addEventListener('click', carregar);

carregar();
