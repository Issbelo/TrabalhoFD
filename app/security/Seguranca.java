package security;

import controllers.Logins;
import models.Perfil;
import play.mvc.Before;
import play.mvc.Controller;

public class Seguranca extends Controller {
	
	@Before(priority = 1)
	static void verificarAutenticacao() {
		if (!session.contains("usuarioLogado")) {
			Logins.form();
		}
	}

	@Before(priority = 2)
	static void verificarAdministrador() {
		String perfil = session.get("perfilUsuario");
		Administrator possuiAnotacaoAdministrador = getActionAnnotation(Administrator.class);
		if (possuiAnotacaoAdministrador != null && !Perfil.ADMIN.name().equals(perfil)) {
			forbidden("Acesso restrito aos administradores do sistema");
		}
	}

	/** Roda ANTES do binding: se a action é de salvar e o form traz id (edição), só ADMIN. */
	@Before(priority = 3)
	static void verificarEdicao() {
		if (getActionAnnotation(AdminParaEditar.class) == null) {
			return;
		}
		boolean edicao = !vazio(params.get("p.id")) || !vazio(params.get("f.id"));
		if (edicao && !Perfil.ADMIN.name().equals(session.get("perfilUsuario"))) {
			forbidden("Somente administradores podem editar registros existentes");
		}
	}

	private static boolean vazio(String s) {
		return s == null || s.trim().isEmpty();
	}
}
