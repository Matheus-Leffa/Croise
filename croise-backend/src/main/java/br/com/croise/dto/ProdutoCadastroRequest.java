package br.com.croise.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProdutoCadastroRequest(
		@NotBlank String nome,
		@NotBlank String descricao,
		@NotNull BigDecimal preco,
		@NotNull Long categoriaId,
		@NotNull Boolean publicado) {
}
