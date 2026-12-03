package br.com.croise.dto;

import java.math.BigDecimal;

public record ProdutoResumoResponse(
		Long id,
		String nome,
		BigDecimal preco,
		String imagemPrincipalUrl) {
}
