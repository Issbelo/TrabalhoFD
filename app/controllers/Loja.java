package controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import models.Produto;
import models.Status;
import play.cache.Cache;
import play.mvc.Controller;

public class Loja extends Controller {
	 // Identifica o carrinho do visitante
    private static String obterCarrinhoId() {
        String id = session.get("carrinhoId");

        if (id == null) {
            id = java.util.UUID.randomUUID().toString();
            session.put("carrinhoId", id);
        }

        return id;
    }

    // Adiciona produto ao carrinho
    public static void adicionar(Long produtoId) {

        String chave = "carrinho:" + obterCarrinhoId();

        Map<Long, Integer> carrinho =
            (Map<Long, Integer>) Cache.get(chave);

        if (carrinho == null) {
            carrinho = new HashMap<Long, Integer>();
        }

        Integer quantidade = carrinho.get(produtoId);

        carrinho.put(produtoId,
            quantidade == null ? 1 : quantidade + 1);

        Cache.set(chave, carrinho, "30mn");

        flash.success("Produto adicionado ao carrinho!");

        listar(null);
    }
    
    public static void finalizar() {

        String chave = "carrinho:" + obterCarrinhoId();

        Map<Long, Integer> carrinho =
            (Map<Long, Integer>) Cache.get(chave);

        if (carrinho == null || carrinho.isEmpty()) {
            flash.error("Seu carrinho está vazio!");
            carrinho();
            return;
        }

        // Primeiro verifica se existe estoque suficiente
        for (Long id : carrinho.keySet()) {

            Produto p = Produto.findById(id);
            Integer quantidade = carrinho.get(id);

            if (p == null || p.quantidade < quantidade) {
                flash.error("Estoque insuficiente para um dos produtos!");
                carrinho();
                return;
            }
        }

        // Depois realiza a baixa no estoque
        for (Long id : carrinho.keySet()) {

            Produto p = Produto.findById(id);

            p.quantidade -= carrinho.get(id);
            p.save();
        }

        Cache.delete(chave);

        flash.success("Compra realizada com sucesso!");

        listar(null);
    }
    
    public static void carrinho() {

        String chave = "carrinho:" + obterCarrinhoId();

        Map<Long, Integer> carrinho =
            (Map<Long, Integer>) Cache.get(chave);

        List<Produto> produtos = new ArrayList<Produto>();

        double total = 0;
        
        if (carrinho != null) {

            for (Long id : carrinho.keySet()) {

                Produto p = Produto.findById(id);

                if (p != null) {
                    produtos.add(p);

                    total += p.preco * carrinho.get(id);
                }
            }
        }

        render(produtos, carrinho, total);
    }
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
    public static void remover(Long produtoId) {

        String chave = "carrinho:" + obterCarrinhoId();

        Map<Long, Integer> carrinho =
            (Map<Long, Integer>) Cache.get(chave);

        if (carrinho != null) {
            carrinho.remove(produtoId);

            if (carrinho.isEmpty()) {
                Cache.delete(chave);
            } else {
                Cache.set(chave, carrinho, "30mn");
            }
        }

        flash.success("Produto removido do carrinho!");

        carrinho();
    }
    
    public static void alterarQuantidade(Long produtoId, Integer quantidade) {

        String chave = "carrinho:" + obterCarrinhoId();

        Map<Long, Integer> carrinho =
            (Map<Long, Integer>) Cache.get(chave);

        Produto p = Produto.findById(produtoId);

        if (carrinho == null || p == null) {
            renderJSON("{\"sucesso\":false}");
            return;
        }

        if (quantidade <= 0) {
            carrinho.remove(produtoId);
        } else if (quantidade <= p.quantidade) {
            carrinho.put(produtoId, quantidade);
        } else {
            renderJSON("{\"sucesso\":false,\"mensagem\":\"Estoque insuficiente\"}");
            return;
        }

        if (carrinho.isEmpty()) {
            Cache.delete(chave);
        } else {
            Cache.set(chave, carrinho, "30mn");
        }

        renderJSON("{\"sucesso\":true}");
    }
    public static void adicionarAjax(Long produtoId) {

        String chave = "carrinho:" + obterCarrinhoId();

        Map<Long, Integer> carrinho =
            (Map<Long, Integer>) Cache.get(chave);

        Produto p = Produto.findById(produtoId);

        if (p == null || p.quantidade <= 0) {
            renderJSON("{\"sucesso\":false}");
            return;
        }

        if (carrinho == null) {
            carrinho = new HashMap<Long, Integer>();
        }

        Integer quantidade = carrinho.get(produtoId);

        if (quantidade == null) {
            quantidade = 0;
        }

        if (quantidade >= p.quantidade) {
            renderJSON("{\"sucesso\":false,\"mensagem\":\"Estoque insuficiente\"}");
            return;
        }

        carrinho.put(produtoId, quantidade + 1);

        Cache.set(chave, carrinho, "30mn");

        renderJSON("{\"sucesso\":true,\"quantidade\":" + (quantidade + 1) + "}");
    }
}

