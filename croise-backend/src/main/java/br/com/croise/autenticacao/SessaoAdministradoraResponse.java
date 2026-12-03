package br.com.croise.autenticacao;

public record SessaoAdministradoraResponse(boolean autenticado, String email, String nome) {
}
