package br.com.croise.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProdutoDetalheResponse(
		Long id,
		String nome,
		String descricao,
		BigDecimal preco,
		Long categoriaId,
		String categoriaNome,
		List<String> imagens) {
}
