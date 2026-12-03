package br.com.croise.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProdutoAdminResponse(
		Long id,
		String nome,
		String descricao,
		BigDecimal preco,
		Long categoriaId,
		String categoriaNome,
		boolean publicado,
		boolean exclusaoPendente,
		List<ImagemAdminResponse> imagens) {
}
