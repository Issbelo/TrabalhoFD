package validators;

import play.data.validation.Check;

public class CnpjCheck extends Check {
	
	@Override
	public boolean isSatisfied(Object objetoValidado, Object valor) {
		setMessage("validation.cnpj");
		if (valor == null || valor.toString().trim().isEmpty()) {
			return true;
		}
		
		return Cnpj.valido(valor.toString());
	}

}
