package models;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.OneToOne;
import play.data.validation.CheckWith;
import play.data.validation.MaxSize;
import play.data.validation.Required;
import play.db.jpa.Blob;
import play.db.jpa.Model;
import validators.CnpjCheck;

@Entity
public class Fornecedor extends Model{
	
	@Required
	@MaxSize(100)
	public String nome;
	
	@Required
	@CheckWith(CnpjCheck.class)
	public String cnpj;
	
	public String cep;
	public String telefone;
	public String cidade;
	public String uf;

	@Enumerated(EnumType.STRING)
	public Status status;
	
	public Blob foto;

	public Fornecedor() {
		status = Status.DISPONIVEL;
	}
	

}
