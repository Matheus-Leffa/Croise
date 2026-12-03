package br.com.croise.categoria;

public record CategoriaResponse(Long id, String nome, String descricao) {

	public static CategoriaResponse from(Categoria categoria) {
		return new CategoriaResponse(categoria.getId(), categoria.getNome(), categoria.getDescricao());
	}
}
