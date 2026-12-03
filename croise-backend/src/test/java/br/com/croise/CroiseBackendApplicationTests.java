package br.com.croise;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import tools.jackson.databind.ObjectMapper;

import br.com.croise.administradora.Administradora;
import br.com.croise.administradora.AdministradoraRepository;
import br.com.croise.administradora.InicializacaoAdministradora;
import br.com.croise.autenticacao.CsrfTokenResponse;

@SpringBootTest(properties = {
		"croise.administradora.nome=Administradora de teste",
		"croise.administradora.email=admin@croise.test",
		"croise.administradora.senha-inicial=senha-de-teste-123"
})
@AutoConfigureMockMvc
class CroiseBackendApplicationTests {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private AdministradoraRepository administradoraRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private InicializacaoAdministradora inicializacaoAdministradora;

	@Test
	void contextLoads() {
	}

	@Test
	void initialAdministratorIsCreatedOnceWithEncodedPassword() throws Exception {
		assertEquals(1, administradoraRepository.count());
		Administradora administradora = administradoraRepository.findByEmail("admin@croise.test").orElseThrow();
		assertNotEquals("senha-de-teste-123", administradora.getSenha());
		assertTrue(passwordEncoder.matches("senha-de-teste-123", administradora.getSenha()));

		inicializacaoAdministradora.run(new DefaultApplicationArguments(new String[0]));

		assertEquals(1, administradoraRepository.count());
	}

	@Test
	@Transactional
	void categoryDeletionIsRestrictedWhenProductsExist() {
		Long categoryId = jdbcTemplate.queryForObject(
				"INSERT INTO categoria (nome) VALUES (?) RETURNING id",
				Long.class,
				"Categoria de teste");
		jdbcTemplate.update(
				"INSERT INTO produto (nome, descricao, preco, publicado, categoria_id) VALUES (?, ?, ?, ?, ?)",
				"Produto de teste",
				"Descrição de teste",
				BigDecimal.ONE,
				false,
				categoryId);

		Assertions.assertThrows(
				DataIntegrityViolationException.class,
				() -> jdbcTemplate.update("DELETE FROM categoria WHERE id = ?", categoryId));
	}

	@Test
	void protectedSessionEndpointRejectsAnonymousRequests() throws Exception {
		mockMvc.perform(get("/api/auth/me"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void loginRequiresCsrfToken() throws Exception {
		mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"admin@croise.test\",\"senha\":\"senha-de-teste-123\"}"))
				.andExpect(status().isForbidden());
	}

	@Test
	void validCsrfTokenAndCredentialsCreateAnAuthenticatedSession() throws Exception {
		MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf"))
				.andExpect(status().isOk())
				.andReturn();
		CsrfTokenResponse csrfToken = objectMapper.readValue(
				csrfResult.getResponse().getContentAsString(),
				CsrfTokenResponse.class);
		MockHttpSession session = (MockHttpSession) csrfResult.getRequest().getSession(false);

		MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
				.session(session)
				.header(csrfToken.headerName(), csrfToken.token())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"admin@croise.test\",\"senha\":\"senha-de-teste-123\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.autenticado").value(true))
				.andReturn();
		MockHttpSession authenticatedSession = (MockHttpSession) loginResult.getRequest().getSession(false);

		mockMvc.perform(get("/api/auth/me").session(authenticatedSession))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("admin@croise.test"));
	}

	@Test
	void corsAllowsOnlyConfiguredFrontendOriginWithCredentials() throws Exception {
		mockMvc.perform(options("/api/auth/login")
				.header("Origin", "http://localhost:4200")
				.header("Access-Control-Request-Method", "POST")
				.header("Access-Control-Request-Headers", "content-type,x-xsrf-token"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"))
				.andExpect(header().string("Access-Control-Allow-Credentials", "true"));
	}

	@Test
	void corsRejectsUnconfiguredFrontendOrigin() throws Exception {
		mockMvc.perform(options("/api/auth/login")
				.header("Origin", "https://nao-autorizado.example")
				.header("Access-Control-Request-Method", "POST"))
				.andExpect(status().isForbidden())
				.andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
	}

	@Test
	void invalidCredentialsAreRejected() throws Exception {
		MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf"))
				.andExpect(status().isOk())
				.andReturn();
		CsrfTokenResponse csrfToken = objectMapper.readValue(
				csrfResult.getResponse().getContentAsString(),
				CsrfTokenResponse.class);
		MockHttpSession session = (MockHttpSession) csrfResult.getRequest().getSession(false);

		mockMvc.perform(post("/api/auth/login")
				.session(session)
				.header(csrfToken.headerName(), csrfToken.token())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"admin@croise.test\",\"senha\":\"incorreta\"}"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void logoutInvalidatesAuthenticatedSession() throws Exception {
		MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf"))
				.andExpect(status().isOk())
				.andReturn();
		CsrfTokenResponse loginCsrf = objectMapper.readValue(
				csrfResult.getResponse().getContentAsString(),
				CsrfTokenResponse.class);
		MockHttpSession session = (MockHttpSession) csrfResult.getRequest().getSession(false);

		MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
				.session(session)
				.header(loginCsrf.headerName(), loginCsrf.token())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"admin@croise.test\",\"senha\":\"senha-de-teste-123\"}"))
				.andExpect(status().isOk())
				.andReturn();
		MockHttpSession authenticatedSession = (MockHttpSession) loginResult.getRequest().getSession(false);
		MvcResult refreshedCsrfResult = mockMvc.perform(get("/api/auth/csrf").session(authenticatedSession))
				.andExpect(status().isOk())
				.andReturn();
		CsrfTokenResponse logoutCsrf = objectMapper.readValue(
				refreshedCsrfResult.getResponse().getContentAsString(),
				CsrfTokenResponse.class);

		mockMvc.perform(post("/api/auth/logout")
				.session(authenticatedSession)
				.header(logoutCsrf.headerName(), logoutCsrf.token()))
				.andExpect(status().isNoContent());
		mockMvc.perform(get("/api/auth/me"))
				.andExpect(status().isUnauthorized());
	}
}
