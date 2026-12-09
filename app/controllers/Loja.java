package controllers;

import java.util.List;

import models.Produto;
import models.Status;
import play.mvc.Controller;

public class Loja extends Controller {

    public static void listar(String texto) {
        List<Produto> lista;

        if (texto == null || texto.trim().isEmpty()) {
            lista = Produto.find(
                "status != ?1 order by nome",
                Status.INDISPONIVEL
            ).fetch();
        } else {
            String busca = "%" + texto.trim().toLowerCase() + "%";
            lista = Produto.find(
                "status != ?1 and (lower(nome) like ?2 or lower(categoria) like ?2) order by nome",
                Status.INDISPONIVEL,
                busca
            ).fetch();
        }

        render(lista, texto);
    }

    public static void detalhar(Long id) {
        Produto p = Produto.findById(id);

        if (p == null || p.status == Status.INDISPONIVEL) {
            notFound();
        }

        render(p);
    }

    public static void verFoto(Long id) {
        Produto p = Produto.findById(id);

        if (p == null || p.status == Status.INDISPONIVEL
                || p.foto == null || !p.foto.exists()) {
            notFound();
        }

        response.setContentTypeIfNotSet(p.foto.type());
        renderBinary(p.foto.get());
    }
}