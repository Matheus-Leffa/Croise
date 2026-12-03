package br.com.croise.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.croise.config.AdministradoraInicialProperties;
import br.com.croise.entity.Administradora;
import br.com.croise.repository.AdministradoraRepository;
import jakarta.validation.Validator;

@Component
public class InicializacaoAdministradora implements ApplicationRunner {

	private static final Logger logger = LoggerFactory.getLogger(InicializacaoAdministradora.class);

	private final AdministradoraRepository repository;
	private final AdministradoraInicialProperties properties;
	private final PasswordEncoder passwordEncoder;
	private final Validator validator;

	public InicializacaoAdministradora(
			AdministradoraRepository repository,
			AdministradoraInicialProperties properties,
			PasswordEncoder passwordEncoder,
			Validator validator) {
		this.repository = repository;
		this.properties = properties;
		this.passwordEncoder = passwordEncoder;
		this.validator = validator;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (repository.count() > 0) {
			logger.info("Bootstrap da administradora ignorado: já existe uma administradora.");
			return;
		}

		if (!validator.validate(properties).isEmpty()) {
			throw new IllegalStateException(
					"Configure ADMIN_NAME, ADMIN_EMAIL válido e ADMIN_INITIAL_PASSWORD para criar a administradora inicial.");
		}

		Administradora administradora = new Administradora(
				properties.nome().trim(),
				properties.email().trim(),
				passwordEncoder.encode(properties.senhaInicial()));
		repository.save(administradora);
		logger.info("Administradora inicial criada.");
	}
}
