package br.com.croise.dto;

import jakarta.validation.constraints.NotBlank;

public record CategoriaRequest(
		@NotBlank String nome,
		String descricao) {
}
