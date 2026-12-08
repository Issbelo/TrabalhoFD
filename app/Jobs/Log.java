package Jobs;

import play.Play;
import play.jobs.Job;
import play.jobs.OnApplicationStart;
import models.Pessoa;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;

import models.Fornecedor;
import models.Perfil;

@OnApplicationStart
public class Log extends Job {

	public void doJob() {
	    if (Pessoa.count() == 0) {
	        Fornecedor f = new Fornecedor();
	        f.nome = "teste";
	        f.cnpj = "4A.37Z.RBP/0001-85";
	        f.save();
	        
	        criar("admin",
	            Play.configuration.getProperty("app.senha.admin", "123456"),
	            Perfil.ADMIN,
	            null);

	        criar("teste",
	            Play.configuration.getProperty("app.senha.teste", "123456"),
	            Perfil.FORNECEDOR,
	            f);
	    }
	}

	private void criar(String login, String senha, Perfil perfil, Fornecedor fornecedor) {

	    Pessoa p = new Pessoa();
	    p.login = login;
	    p.definirSenha(senha);
	    p.perfil = perfil;
	    p.fornecedor = fornecedor;
	    p.save();
	}
}