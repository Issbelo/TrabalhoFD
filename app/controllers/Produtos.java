package controllers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import models.Fornecedor;
import models.Produto;
import models.Status;
import play.mvc.Controller;
import play.mvc.With;
import security.Administrator;
import security.Seguranca;
import play.data.validation.Valid;
import play.data.validation.Validation;

@With(Seguranca.class)
public class Produtos extends Controller {

	private static final long TAMANHO_MAX_FOTO = 2L * 1024 * 1024; // 2 MB
	private static final List<String> CATEGORIAS = Arrays.asList("Moda", "Tecnologia", "Casa", "Outros");

	/** Consulta usada pela listagem normal e pela busca AJAX. */
	private static List<Produto> consultar(String texto, String categoria, int limite, Long fornecedorId) {
	    StringBuilder hql = new StringBuilder("status != ?1");
	    List<Object> params = new ArrayList<Object>();
	    params.add(Status.INDISPONIVEL);

	    if (texto != null && !texto.trim().isEmpty()) {
	        params.add("%" + texto.trim().toLowerCase() + "%");
	        int i = params.size();

	        hql.append(" and (lower(nome) like ?").append(i)
	           .append(" or lower(categoria) like ?").append(i)
	           .append(")");
	    }

	    if (categoria != null && !categoria.trim().isEmpty()) {
	        params.add(categoria.trim());
	        hql.append(" and categoria = ?").append(params.size());
	    }

	    // Filtra somente os produtos do fornecedor logado
	    if (fornecedorId != null) {
	        params.add(fornecedorId);
	        hql.append(" and fornecedor.id = ?").append(params.size());
	    }

	    hql.append(" order by nome");

	    return Produto.find(hql.toString(), params.toArray()).fetch(limite);
	}

	public static void listar(String texto) {
	    String perfil = session.get("perfilUsuario");

	    List<Produto> lista;

	    if ("FORNECEDOR".equals(perfil)) {
	        Long fornecedorId = Long.parseLong(session.get("idFornecedor"));

	        lista = consultar(texto, null, 500, fornecedorId);
	    } else {
	        lista = consultar(texto, null, 500, null);
	    }

	    List<String> categorias = CATEGORIAS;
	    render(lista, texto, categorias);
	}

	/** Endpoint AJAX: devolve JSON, sem recarregar a página. */
	public static void buscar(String texto, String categoria) {
	    String perfil = session.get("perfilUsuario");
	    Long fornecedorId = null;

	    if ("FORNECEDOR".equals(perfil)) {
	        fornecedorId = Long.parseLong(session.get("idFornecedor"));
	    }

	    List<Produto> lista = consultar(texto, categoria, 100, fornecedorId);

	    List<Map<String, Object>> json = new ArrayList<Map<String, Object>>();

	    for (Produto p : lista) {
	        Map<String, Object> m = new LinkedHashMap<String, Object>();
	        m.put("id", p.id);
	        m.put("nome", p.nome);
	        m.put("descricao", p.descricao == null ? "" : p.descricao);
	        m.put("preco", p.preco);
	        m.put("quantidade", p.quantidade);
	        m.put("categoria", p.categoria);
	        m.put("fornecedorId", p.fornecedor.id);
	        m.put("fornecedor", p.fornecedor.nome);

	        json.add(m);
	    }

	    renderJSON(json);
	}

	public static void verFoto(Long id) {
		Produto p = Produto.findById(id);
		if (p != null && p.foto != null && p.foto.exists()) {
			response.setContentTypeIfNotSet(p.foto.type());
			renderBinary(p.foto.get());
		} else {
			notFound();
		}
	}

	public static void salvar(@Valid Produto p) {
		validarExtras(p);
		if (validation.hasErrors()) {
			List<Fornecedor> listaF = fornecedoresAtivos();
			renderTemplate("Produtos/form.html", p, listaF);   // o nome "p" precisa ser o da view
		}
		String perfil = session.get("perfilUsuario");

	    if ("ADMIN".equals(perfil)) {
	    	p.save();
			flash.success("Produto salvo com sucesso!");
			listar(null);
	    }

	    // Fornecedor só pode editar seus próprios produtos
	    if ("FORNECEDOR".equals(perfil)) {
	        Long fornecedorId = Long.parseLong(session.get("idFornecedor"));

	        if (p.fornecedor.id.equals(fornecedorId)) {
	        	p.save();
	    		flash.success("Produto salvo com sucesso!");
	    		listar(null);
	        }
	    }

	    flash.error("Você não possui permissão para realizar esta ação.");
	    listar(null);
	}

	private static void validarExtras(Produto p) {
		if (p.categoria != null && !CATEGORIAS.contains(p.categoria)) {
			validation.addError("p.categoria", "validation.categoria");
		}
		if (p.fornecedor != null && p.fornecedor.status == Status.INDISPONIVEL) {
			validation.addError("p.fornecedor", "validation.fornecedor.invalido");
		}
		if (p.foto != null && p.foto.exists()) {
			String tipo = p.foto.type();
			if (tipo == null || !tipo.startsWith("image/")) {
				validation.addError("p.foto", "validation.foto.tipo");
			} else if (p.foto.length() > TAMANHO_MAX_FOTO) {
				validation.addError("p.foto", "validation.foto.tamanho");
			}
		}
	}

	private static List<Fornecedor> fornecedoresAtivos() {
		return Fornecedor.find("status != ?1 order by nome", Status.INDISPONIVEL).fetch();
	}

	public static void form() {
		Produto p = new Produto();
		 Fornecedor fornecedorLogado = null;

		    if ("FORNECEDOR".equals(session.get("perfilUsuario"))) {
		        String id = session.get("idFornecedor");
		        if (id == null) {
		            forbidden();
		        }
		        fornecedorLogado = Fornecedor.findById(Long.parseLong(id));
		        if (fornecedorLogado == null) {
		            forbidden();
		        }
		        p.fornecedor = fornecedorLogado;
		    }

		List<Fornecedor> listaF = fornecedoresAtivos();
		render(p, listaF, fornecedorLogado);
	}

	public static void remover(Long id) {
		Produto produto = Produto.findById(id);
		if (produto == null) {
			flash.error("Produto não encontrado!");
			listar(null);
		}
		String perfil = session.get("perfilUsuario");
		 if ("ADMIN".equals(perfil)) {
			 produto.status = Status.INDISPONIVEL;
				produto.save();
				flash.success("Produto removido com sucesso!");
				listar(null);
		    }

		    // Fornecedor só pode remover seus próprios produtos
		    if ("FORNECEDOR".equals(perfil)) {
		        Long fornecedorId = Long.parseLong(session.get("idFornecedor"));

		        if (produto.fornecedor.id.equals(fornecedorId)) {
		        	produto.status = Status.INDISPONIVEL;
		    		produto.save();
		    		flash.success("Produto removido com sucesso!");
		    		listar(null);
		        }
		    }


	public static void editar(Long id) {
		Produto p = Produto.findById(id);
		if (p == null) {
			flash.error("Produto não encontrado!");
			listar(null);
		}
		 Fornecedor fornecedorLogado = null;

		    if ("FORNECEDOR".equals(session.get("perfilUsuario"))) {
		        String idF = session.get("idFornecedor");
		        if (idF == null) {
		            forbidden();
		        }
		        fornecedorLogado = Fornecedor.findById(Long.parseLong(idF));
		        if (fornecedorLogado == null) {
		            forbidden();
		        }
		        p.fornecedor = fornecedorLogado;
		    }
		    
		List<Fornecedor> listaF = fornecedoresAtivos();
		renderTemplate("Produtos/form.html", p, listaF, fornecedorLogado);
	}

	public static void detalhar(Long id, String url) {
		Produto p = Produto.findById(id);
		if (p == null) {
			flash.error("Produto não encontrado!");
			listar(null);
		}
		List<Produto> produtos = Produto
				.find("categoria = ?1 and status != ?2 and id != ?3", p.categoria, Status.INDISPONIVEL, id).fetch();
		render(p, url, produtos);
	}
}
