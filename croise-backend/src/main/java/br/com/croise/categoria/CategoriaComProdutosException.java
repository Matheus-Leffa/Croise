package br.com.croise.categoria;

public class CategoriaComProdutosException extends RuntimeException {

	public CategoriaComProdutosException() {
		super("Reclassifique os produtos antes de excluir esta categoria.");
	}
}
