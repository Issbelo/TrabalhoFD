package Jobs;

import play.Play;
import play.jobs.Job;
import play.jobs.OnApplicationStart;
import models.Pessoa;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import models.Perfil;

@OnApplicationStart
public class Log extends Job {

	public void doJob() {
		if (Pessoa.count() == 0) {
			criar("admin", Play.configuration.getProperty("app.senha.admin", "123456"), Perfil.ADMIN);
			criar("teste", Play.configuration.getProperty("app.senha.teste", "123456"), Perfil.FORNECEDOR);
		}
	}

	private void criar(String login, String senha, Perfil perfil) {
		Pessoa p = new Pessoa();
		p.login = login;
		p.definirSenha(senha);
		p.perfil = perfil;
		p.save();
	}
}