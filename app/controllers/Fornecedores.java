package controllers;

import java.util.List;

import models.Fornecedor;
import models.Perfil;
import models.Pessoa;
import models.Produto;
import models.Status;
import play.data.validation.Valid;
import play.data.validation.Validation;
import play.db.jpa.JPABase;
import play.mvc.Controller;
import play.mvc.With;
import security.AdminParaEditar;
import security.Administrator;
import security.Seguranca;
import validators.Cnpj;

@With(Seguranca.class)
public class Fornecedores extends Controller {

	private static final long TAMANHO_MAX_FOTO = 2L * 1024 * 1024; // 2 MB

	public static void listar(String texto) {
		List<Fornecedor> lista;
		if (texto == null || texto.trim().isEmpty()) {
			lista = Fornecedor.find("status != ?1 order by nome", Status.INDISPONIVEL).fetch();
			render(lista);
		} else {
			lista = Fornecedor.find("status != ?1 and lower(nome) like ?2 order by nome", Status.INDISPONIVEL,
					"%" + texto.trim().toLowerCase() + "%").fetch();
			render(lista, texto);
		}
	}

	public static void verFoto(Long id) {
		Fornecedor f = Fornecedor.findById(id);
		if (f == null || f.foto == null || !f.foto.exists()) {
			notFound();
		}
		response.setContentTypeIfNotSet(f.foto.type());
		renderBinary(f.foto.get());
	}

	@Administrator
	public static void salvar(@Valid Fornecedor f, String login, String senha) {
		validarExtras(f);
		if (validation.hasErrors()) {
			renderTemplate("Fornecedores/form.html", f);   // o nome "f" precisa ser o da view
		}
		f.save();
		Pessoa p = Pessoa.find("byFornecedor", f).first();

		if (p == null) {
		    p = new Pessoa();
		    p.perfil = Perfil.FORNECEDOR;
		    p.fornecedor = f;
		}

		p.login = login;

		if (senha != null && !senha.isEmpty()) {
		    p.definirSenha(senha);
		}

		p.save();
		flash.success("Fornecedor salvo com sucesso!");
		listar(null);
	}

	/** CNPJ único e normalizado, e validação do arquivo de foto. */
	private static void validarExtras(Fornecedor f) {
		if (f.cnpj != null && !validation.hasError("f.cnpj")) {
			f.cnpj = Cnpj.formatar(f.cnpj);
			long iguais = (f.id == null)
					? Fornecedor.count("cnpj = ?1", f.cnpj)
					: Fornecedor.count("cnpj = ?1 and id != ?2", f.cnpj, f.id);
			if (iguais > 0) {
				validation.addError("f.cnpj", "validation.cnpj.duplicado");
			}
		}
		if (f.foto != null && f.foto.exists()) {
			String tipo = f.foto.type();
			if (tipo == null || !tipo.startsWith("image/")) {
				validation.addError("f.foto", "validation.foto.tipo");
			} else if (f.foto.length() > TAMANHO_MAX_FOTO) {
				validation.addError("f.foto", "validation.foto.tamanho");
			}
		}
	}

	public static void form() {
		Fornecedor f = new Fornecedor();
		render(f);
	}

	@Administrator
	public static void remover(Long id) {
		Fornecedor fornecedor = Fornecedor.findById(id);
		if (fornecedor == null) {
			flash.error("Fornecedor não encontrado!");
			listar(null);
		}
		long ativos = Produto.count("fornecedor = ?1 and status != ?2", fornecedor, Status.INDISPONIVEL);
		if (ativos > 0) {
			flash.error("Não é possível remover: o fornecedor possui " + ativos
					+ " produto(s) ativo(s). Remova ou transfira os produtos antes.");
			listar(null);
		}
		fornecedor.status = Status.INDISPONIVEL;
		fornecedor.save();
		flash.success("Fornecedor removido com sucesso!");
		listar(null);
	}

	@Administrator
	public static void editar(Long id) {
		Fornecedor f = Fornecedor.findById(id);
		if (f == null) {
			flash.error("Fornecedor não encontrado!");
			listar(null);
		}
		renderTemplate("Fornecedores/form.html", f);
	}

	public static void detalhar(Long id, String url) {   // precisa ser static
		Fornecedor f = Fornecedor.findById(id);
		if (f == null) {
			flash.error("Fornecedor não encontrado!");
			listar(null);
		}
		List<Produto> produtos = Produto.find("fornecedor = ?1 and status != ?2", f, Status.INDISPONIVEL).fetch();
		render(f, url, produtos);
	}
}
