(function () {
    'use strict';

    var tabela = document.getElementById('tabelaProdutos');
    if (!tabela) { return; }

    var campo = document.getElementById('campoBusca');
    var filtro = document.getElementById('filtroCategoria');
    var formulario = document.getElementById('formBusca');
    var corpo = document.getElementById('corpoTabela');
    var contador = document.getElementById('contadorResultados');
    var spinner = document.getElementById('indicadorBusca');

    var admin = tabela.getAttribute('data-admin') === 'true';
    var colunas = tabela.querySelectorAll('thead th').length;
    var urls = {
        buscar: tabela.getAttribute('data-url-buscar'),
        detalhar: tabela.getAttribute('data-url-detalhar'),
        fornecedor: tabela.getAttribute('data-url-fornecedor'),
        editar: tabela.getAttribute('data-url-editar'),
        remover: tabela.getAttribute('data-url-remover')
    };

    var temporizador = null;
    var numeroRequisicao = 0;   // descarta respostas antigas que chegam fora de ordem

    function comId(modelo, id) { return modelo.replace('-1', id); }

    function comVoltar(url) {
        return url + (url.indexOf('?') >= 0 ? '&' : '?') + 'url=' + encodeURIComponent(location.pathname);
    }

    function celula(texto, classe) {
        var td = document.createElement('td');
        if (classe) { td.className = classe; }
        if (texto !== undefined && texto !== null) { td.textContent = texto; }   // textContent evita XSS
        return td;
    }

    function link(texto, href, classe) {
        var a = document.createElement('a');
        a.href = href;
        a.textContent = texto;
        if (classe) { a.className = classe; }
        return a;
    }

    function icone(nome) {
        var i = document.createElement('i');
        i.className = 'bi ' + nome;
        return i;
    }

    function criarLinha(p) {
        var tr = document.createElement('tr');

        var tdNome = celula();
        tdNome.appendChild(link(p.nome, comVoltar(comId(urls.detalhar, p.id)), 'fw-semibold'));
        tr.appendChild(tdNome);

        tr.appendChild(celula(p.descricao, 'text-secondary'));
        tr.appendChild(celula('R$ ' + Number(p.preco).toFixed(2), 'text-end'));

        var tdQtd = celula(null, 'text-center');
        if (p.quantidade <= 5) {
            var badge = document.createElement('span');
            badge.className = 'badge text-bg-warning';
            badge.textContent = p.quantidade;
            tdQtd.appendChild(badge);
        } else {
            tdQtd.textContent = p.quantidade;
        }
        tr.appendChild(tdQtd);

        var tdCat = celula();
        var pill = document.createElement('span');
        pill.className = 'badge rounded-pill text-bg-light border';
        pill.textContent = p.categoria;
        tdCat.appendChild(pill);
        tr.appendChild(tdCat);

        var tdForn = celula();
        tdForn.appendChild(link(p.fornecedor, comVoltar(comId(urls.fornecedor, p.fornecedorId))));
        tr.appendChild(tdForn);

        if (admin) {
            var tdAcoes = celula(null, 'text-center text-nowrap');

            var editar = link('', comId(urls.editar, p.id), 'btn btn-sm btn-outline-primary');
            editar.title = 'Editar';
            editar.appendChild(icone('bi-pencil'));
            tdAcoes.appendChild(editar);
            tdAcoes.appendChild(document.createTextNode(' '));

            var remover = document.createElement('button');
            remover.type = 'button';
            remover.className = 'btn btn-sm btn-outline-danger';
            remover.title = 'Remover';
            remover.setAttribute('data-bs-toggle', 'modal');
            remover.setAttribute('data-bs-target', '#modalConfirmar');
            remover.setAttribute('data-href', comId(urls.remover, p.id));
            remover.setAttribute('data-nome', p.nome);
            remover.appendChild(icone('bi-trash'));
            tdAcoes.appendChild(remover);

            tr.appendChild(tdAcoes);
        }
        return tr;
    }

    function mostrarMensagemVazia(texto) {
        var tr = document.createElement('tr');
        var td = celula(texto, 'text-center text-muted py-4');
        td.colSpan = colunas;
        tr.appendChild(td);
        corpo.appendChild(tr);
    }

    function atualizarTabela(lista) {
        corpo.innerHTML = '';
        if (lista.length === 0) {
            mostrarMensagemVazia('Nenhum produto encontrado.');
        } else {
            lista.forEach(function (p) { corpo.appendChild(criarLinha(p)); });
        }
        var texto = lista.length + (lista.length === 1 ? ' produto encontrado' : ' produtos encontrados');
        if (lista.length >= 100) { texto += ' (mostrando os 100 primeiros; refine a busca)'; }
        contador.textContent = texto;
        contador.className = 'small text-muted';
    }

    function buscar() {
        var minha = ++numeroRequisicao;
        var parametros = 'texto=' + encodeURIComponent(campo.value.trim())
                       + '&categoria=' + encodeURIComponent(filtro.value);

        spinner.classList.remove('d-none');
        fetch(urls.buscar + '?' + parametros, {
            headers: { 'Accept': 'application/json' },
            credentials: 'same-origin'
        })
        .then(function (resposta) {
            // Sessão expirada: o servidor redireciona para o login (HTML)
            if (resposta.redirected || !resposta.ok) {
                throw new Error(resposta.redirected ? 'sessao' : 'http ' + resposta.status);
            }
            return resposta.json();
        })
        .then(function (lista) {
            if (minha === numeroRequisicao) { atualizarTabela(lista); }
        })
        .catch(function (erro) {
            if (erro.message === 'sessao') { location.reload(); return; }
            contador.textContent = 'Falha ao buscar. Verifique a conexão e tente novamente.';
            contador.className = 'small text-danger';
        })
        .then(function () {
            if (minha === numeroRequisicao) { spinner.classList.add('d-none'); }
        });
    }

    campo.addEventListener('input', function () {
        clearTimeout(temporizador);
        temporizador = setTimeout(buscar, 300);   // espera o usuário parar de digitar
    });
    filtro.addEventListener('change', buscar);
    formulario.addEventListener('submit', function (e) {
        e.preventDefault();
        clearTimeout(temporizador);
        buscar();
    });
})();