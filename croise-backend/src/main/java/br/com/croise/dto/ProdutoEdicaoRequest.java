package br.com.croise.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProdutoEdicaoRequest(
		@NotBlank String nome,
		@NotBlank String descricao,
		@NotNull BigDecimal preco,
		@NotNull Long categoriaId,
		@NotNull Boolean publicado,
		@NotNull @Size(min = 3, max = 3) List<@NotNull Long> ordemImagens) {
}
