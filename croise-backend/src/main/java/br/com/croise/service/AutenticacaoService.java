package br.com.croise.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;

import br.com.croise.dto.LoginRequest;
import br.com.croise.dto.SessaoAdministradoraResponse;
import br.com.croise.entity.Administradora;
import br.com.croise.repository.AdministradoraRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class AutenticacaoService {

	private final AuthenticationManager authenticationManager;
	private final AdministradoraRepository administradoraRepository;
	private final SecurityContextRepository securityContextRepository;
	private final SessionAuthenticationStrategy sessionAuthenticationStrategy;

	public AutenticacaoService(
			AuthenticationManager authenticationManager,
			AdministradoraRepository administradoraRepository,
			SecurityContextRepository securityContextRepository,
			SessionAuthenticationStrategy sessionAuthenticationStrategy) {
		this.authenticationManager = authenticationManager;
		this.administradoraRepository = administradoraRepository;
		this.securityContextRepository = securityContextRepository;
		this.sessionAuthenticationStrategy = sessionAuthenticationStrategy;
	}

	public SessaoAdministradoraResponse autenticar(
			LoginRequest loginRequest,
			HttpServletRequest request,
			HttpServletResponse response) {
		Authentication authentication;
		try {
			authentication = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(loginRequest.email(), loginRequest.senha()));
		} catch (AuthenticationException exception) {
			SecurityContextHolder.clearContext();
			throw exception;
		}

		sessionAuthenticationStrategy.onAuthentication(authentication, request, response);
		SecurityContext context = SecurityContextHolder.createEmptyContext();
		context.setAuthentication(authentication);
		SecurityContextHolder.setContext(context);
		securityContextRepository.saveContext(context, request, response);

		return respostaDaSessao(authentication);
	}

	public SessaoAdministradoraResponse sessaoAtual(Authentication authentication) {
		return respostaDaSessao(authentication);
	}

	private SessaoAdministradoraResponse respostaDaSessao(Authentication authentication) {
		Administradora administradora = administradoraRepository.findByEmail(authentication.getName())
				.orElseThrow(() -> new AuthenticationServiceException("Administradora autenticada não encontrada."));
		return new SessaoAdministradoraResponse(true, administradora.getEmail(), administradora.getNome());
	}
}
