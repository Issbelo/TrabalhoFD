
function adicionarCarrinho(id) {

    fetch(urlAdicionar + '?produtoId=' + id)
        .then(response => response.json())
        .then(data => {

            if (!data.sucesso) {
                alert(data.mensagem || 'Não foi possível adicionar.');
                return;
            }

            atualizarBotao(id, data.quantidade);

            alert('Produto adicionado ao carrinho!');
        });
}

document.addEventListener('DOMContentLoaded', function() {

    var elementos = document.querySelectorAll('.controle-carrinho');

    elementos.forEach(function(elemento) {

        var id = elemento.getAttribute('data-id');

        elemento.querySelector('.btn-adicionar').addEventListener('click', function() {
            adicionarCarrinho(id);
        });

        elemento.querySelector('.btn-menos').addEventListener('click', function() {
            alterarCarrinho(id, -1);
        });

        elemento.querySelector('.btn-mais').addEventListener('click', function() {
            alterarCarrinho(id, 1);
        });

    });

});

function alterarCarrinho(id, operacao) {

    var elemento = document.querySelector(
        '.controle-carrinho[data-id="' + id + '"]'
    );

    var quantidadeAtual = parseInt(
        elemento.querySelector('.quantidade').textContent
    );

    var novaQuantidade = quantidadeAtual + operacao;

    fetch(urlAlterar + '?produtoId=' + id +
          '&quantidade=' + novaQuantidade)
        .then(response => response.json())
        .then(data => {

            if (!data.sucesso) {
                alert(data.mensagem || 'Não foi possível alterar.');
                return;
            }

            if (novaQuantidade <= 0) {
                elemento.querySelector('.btn-adicionar').style.display = 'inline-block';
                elemento.querySelector('.controle-quantidade').style.display = 'none';
            } else {
                atualizarBotao(id, novaQuantidade);
            }
        });
}

function atualizarBotao(id, quantidade) {

    var elemento = document.querySelector(
        '.controle-carrinho[data-id="' + id + '"]'
    );

    elemento.querySelector('.btn-adicionar').style.display = 'none';
    elemento.querySelector('.controle-quantidade').style.display = 'flex';
    elemento.querySelector('.quantidade').textContent = quantidade;
}
document.addEventListener('DOMContentLoaded', function() {

    const modal = document.getElementById('modalConfirmar');

    modal.addEventListener('show.bs.modal', function(event) {

        const botao = event.relatedTarget;

        const href = botao.getAttribute('data-href');
        const nome = botao.getAttribute('data-nome');

        document.getElementById('nomeProduto').textContent = nome;

        document.getElementById('btnConfirmarRemocao').href = href;

    });

});