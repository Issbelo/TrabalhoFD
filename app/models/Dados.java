package models;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import controllers.Produtos;

public class Dados implements Serializable {
	
	public List<Produtos> carrinho;
	
	public Dados() {
		carrinho = new ArrayList<Produtos>();
	}

}
