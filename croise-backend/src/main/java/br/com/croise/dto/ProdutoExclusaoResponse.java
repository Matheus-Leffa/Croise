package br.com.croise.dto;

public record ProdutoExclusaoResponse(Long id, boolean pendente, String mensagem) {
}
