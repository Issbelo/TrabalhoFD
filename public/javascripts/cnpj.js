(function () {
    'use strict';

    var campo = document.getElementById('cnpj');
    var aviso = document.getElementById('cnpjClient');
    if (!campo) { return; }

    var P1 = [5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2];
    var P2 = [6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2];

    function digito(base, pesos) {
        var soma = 0;
        for (var i = 0; i < base.length; i++) {
            soma += (base.charCodeAt(i) - 48) * pesos[i];
        }
        var resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    function valido(valor) {
        var c = valor.replace(/[^0-9A-Za-z]/g, '').toUpperCase();
        if (!/^[0-9A-Z]{12}[0-9]{2}$/.test(c)) { return false; }
        if (/^(.)\1+$/.test(c)) { return false; }
        var dv1 = digito(c.substring(0, 12), P1);
        var dv2 = digito(c.substring(0, 12) + dv1, P2);
        return c.charCodeAt(12) - 48 === dv1 && c.charCodeAt(13) - 48 === dv2;
    }

    // Erro vindo do servidor (ex.: CNPJ duplicado) fica visível até o usuário editar o campo
    var erroDoServidor = campo.getAttribute('data-servidor') === 'true';

    function verificar() {
        var texto = campo.value.trim();
        var erro = texto !== '' && !valido(texto);
        campo.setCustomValidity(erro ? 'CNPJ inválido' : '');
        campo.classList.toggle('is-invalid', erro || erroDoServidor);
        if (aviso) { aviso.classList.toggle('d-block', erro); }
    }

    campo.addEventListener('input', function () {
        erroDoServidor = false;
        var servidor = document.getElementById('cnpjServer');
        if (servidor) { servidor.classList.add('d-none'); }
        verificar();
    });
    campo.addEventListener('blur', verificar);
    verificar();
})();
