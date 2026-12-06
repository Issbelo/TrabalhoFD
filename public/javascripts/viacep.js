(function () {
    var cep = document.getElementById('cep');
    var logradouro = document.getElementById('logradouro');
    var bairro = document.getElementById('bairro');
    var cidade = document.getElementById('cidade');
    var uf = document.getElementById('uf');
    var status = document.getElementById('cepStatus');

    if (!cep) {
        return;
    }

    function limparEndereco() {
        logradouro.value = '';
        bairro.value = '';
        cidade.value = '';
        uf.value = '';
    }

    function buscarCep() {
        var numero = cep.value.replace(/\D/g, '');

        if (numero.length !== 8) {
            return;
        }

        limparEndereco();
        status.textContent = 'Buscando endereço...';

		fetch('https://viacep.com.br/ws/' + numero + '/json/')
            .then(function (resposta) {
                if (!resposta.ok) {
                    throw new Error('Falha na consulta');
                }
                return resposta.json();
            })
            .then(function (dados) {
                if (dados.erro) {
                    status.textContent = 'CEP não encontrado.';
                    return;
                }

                logradouro.value = dados.logradouro || '';
                bairro.value = dados.bairro || '';
                cidade.value = dados.localidade || '';
                uf.value = dados.uf || '';
                status.textContent = 'Endereço preenchido pelo CEP.';
            })
            .catch(function () {
                status.textContent = 'Não foi possível consultar o CEP.';
            });
    }

    cep.addEventListener('blur', buscarCep);
})();