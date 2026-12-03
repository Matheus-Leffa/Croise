package br.com.croise.autenticacao;

public record CsrfTokenResponse(String headerName, String token) {
}
