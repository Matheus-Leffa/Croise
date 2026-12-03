package br.com.croise.administradora;

import org.springframework.boot.context.properties.ConfigurationProperties;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@ConfigurationProperties(prefix = "croise.administradora")
public record AdministradoraInicialProperties(
		@NotBlank String nome,
		@NotBlank @Email String email,
		@NotBlank String senhaInicial) {
}
