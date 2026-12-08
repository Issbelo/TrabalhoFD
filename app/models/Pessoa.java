package models;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.OneToOne;
import play.data.validation.MaxSize;
import play.data.validation.Required;
import play.db.jpa.Model;
import security.Senha;

@Entity
public class Pessoa extends Model {

	 @Required
	    @MaxSize(50)
	    @Column(unique = true)
	    public String login;

	    /** Guarda SEMPRE o hash. Use definirSenha(). */
	    @Required
	    public String senha;

	    @Enumerated(EnumType.STRING)
	    public Perfil perfil;
	    
	    @OneToOne(optional = true)
	    public Fornecedor fornecedor;

	    public void definirSenha(String senhaPura) {
	        this.senha = Senha.gerarHash(senhaPura);
	    }

	    public static Pessoa autenticar(String login, String senha) {
	        if (login == null || senha == null) {
	            return null;
	        }
	        Pessoa p = Pessoa.find("byLogin", login).first();
	        if (p != null && Senha.confere(senha, p.senha)) {
	            return p;
	        }
	        return null;
	    }
	}