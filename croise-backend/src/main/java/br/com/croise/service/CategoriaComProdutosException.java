package br.com.croise.service;

public class CategoriaComProdutosException extends RuntimeException {

	public CategoriaComProdutosException() {
		super("Reclassifique os produtos antes de excluir esta categoria.");
	}
}
