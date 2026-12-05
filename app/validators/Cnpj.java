package validators;

public final class Cnpj {
	
	private static final int[] PESOS_DV1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
	private static final int[] PESOS_DV2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
	
	private Cnpj() {
		
	}
	
	public static String limpar(String valor) {
		if (valor == null) {
			return "";
		}
		
		return valor.replaceAll("[^0-9A-Za-z]", "").toUpperCase();

	}
	
	public static boolean valido(String valor) {
		String c = limpar(valor);
		if (!c.matches("[0-9A-Z]{12}[0-9]{2}")) {
			return false;
		}
		
		if (c.chars().distinct().count() == 1) {
			return false;
		}
		
		int dv1 = digito(c.substring(0, 12), PESOS_DV1);
		int dv2 = digito(c.substring(0, 12) + dv1, PESOS_DV2);
		return c.charAt(12) - '0' == dv1 && c.charAt(13) - '0' == dv2;
	}
	
	public static String formatar(String valor) {
		String c = limpar(valor);
		if (c.length() !=14) {
			return valor;
		}
		
		return c.substring(0, 2) + "." + c.substring(2, 5) + "." + c.substring(5, 8) 
		        + "/" + c.substring(8, 12) + "-" + c.substring(12);
	}
	
	private static int digito(String base, int[] pesos) {
		int soma = 0;
		for (int i = 0; i < base.length(); i++) {
			soma += (base.charAt(i) - 48) * pesos[i];
		}
		
		int resto = soma % 11;
		return resto < 2 ? 0 : 11 - resto;
	}

}
