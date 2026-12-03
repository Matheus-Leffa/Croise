package br.com.croise.controller;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.ObjectMapper;

import br.com.croise.dto.CategoriaRequest;
import br.com.croise.dto.CsrfTokenResponse;

@SpringBootTest(properties = {
		"croise.administradora.nome=Administradora de teste",
		"croise.administradora.email=admin@croise.test",
		"croise.administradora.senha-inicial=senha-de-teste-123",
		"croise.seguranca.cors.origens=http://localhost:4200"
})
@AutoConfigureMockMvc
@Transactional
class CategoriaControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void publicCategoryListDoesNotRequireAuthentication() throws Exception {
		jdbcTemplate.update(
				"INSERT INTO categoria (nome, descricao) VALUES (?, ?)",
				"Categoria pública de teste",
				"Visível no catálogo");

		mockMvc.perform(get("/api/categorias"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Categoria pública de teste")));
	}

	@Test
	void administratorCanCreateEditAndListCategory() throws Exception {
		SessaoAutenticada sessao = autenticarAdministradora();
		CategoriaRequest criacao = new CategoriaRequest("Tops", "Peças para a parte superior.");

		MvcResult criacaoResult = mockMvc.perform(post("/api/admin/categorias")
				.session(sessao.session())
				.header(sessao.csrf().headerName(), sessao.csrf().token())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(criacao)))
				.andExpect(status().isCreated())
				.andExpect(header().exists("Location"))
				.andExpect(jsonPath("$.nome").value("Tops"))
				.andReturn();
		long categoriaId = objectMapper.readTree(criacaoResult.getResponse().getContentAsString())
				.get("id")
				.longValue();

		mockMvc.perform(put("/api/admin/categorias/{id}", categoriaId)
				.session(sessao.session())
				.header(sessao.csrf().headerName(), sessao.csrf().token())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(
						new CategoriaRequest("Tops e blusas", "Categoria atualizada."))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nome").value("Tops e blusas"));

		mockMvc.perform(get("/api/categorias"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Categoria atualizada.")));
	}

	@Test
	void categoryWritesRequireAdministratorSession() throws Exception {
		MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf"))
				.andExpect(status().isOk())
				.andReturn();
		CsrfTokenResponse csrf = objectMapper.readValue(
				csrfResult.getResponse().getContentAsString(),
				CsrfTokenResponse.class);
		MockHttpSession session = (MockHttpSession) csrfResult.getRequest().getSession(false);

		mockMvc.perform(post("/api/admin/categorias")
				.session(session)
				.header(csrf.headerName(), csrf.token())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(new CategoriaRequest("Tops", null))))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void categoryNameMustNotBeBlank() throws Exception {
		SessaoAutenticada sessao = autenticarAdministradora();

		mockMvc.perform(post("/api/admin/categorias")
				.session(sessao.session())
				.header(sessao.csrf().headerName(), sessao.csrf().token())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(new CategoriaRequest("   ", null))))
				.andExpect(status().isBadRequest());
	}

	@Test
	void categoryWithProductsCannotBeDeleted() throws Exception {
		Long categoriaId = jdbcTemplate.queryForObject(
				"INSERT INTO categoria (nome) VALUES (?) RETURNING id",
				Long.class,
				"Categoria vinculada");
		jdbcTemplate.update(
				"INSERT INTO produto (nome, descricao, preco, publicado, categoria_id) VALUES (?, ?, ?, ?, ?)",
				"Produto vinculado",
				"Descrição",
				1,
				false,
				categoriaId);
		SessaoAutenticada sessao = autenticarAdministradora();

		mockMvc.perform(delete("/api/admin/categorias/{id}", categoriaId)
				.session(sessao.session())
				.header(sessao.csrf().headerName(), sessao.csrf().token()))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.mensagem").value(
						"Reclassifique os produtos antes de excluir esta categoria."));

		assertEquals(1, jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM categoria WHERE id = ?",
				Integer.class,
				categoriaId));
		assertEquals(1, jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM produto WHERE categoria_id = ?",
				Integer.class,
				categoriaId));
	}

	@Test
	void unusedCategoryCanBeDeleted() throws Exception {
		Long categoriaId = jdbcTemplate.queryForObject(
				"INSERT INTO categoria (nome) VALUES (?) RETURNING id",
				Long.class,
				"Categoria sem produtos");
		SessaoAutenticada sessao = autenticarAdministradora();

		mockMvc.perform(delete("/api/admin/categorias/{id}", categoriaId)
				.session(sessao.session())
				.header(sessao.csrf().headerName(), sessao.csrf().token()))
				.andExpect(status().isNoContent());

		assertEquals(0, jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM categoria WHERE id = ?",
				Integer.class,
				categoriaId));
	}

	private SessaoAutenticada autenticarAdministradora() throws Exception {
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
		MvcResult csrfAfterLogin = mockMvc.perform(get("/api/auth/csrf").session(authenticatedSession))
				.andExpect(status().isOk())
				.andReturn();
		CsrfTokenResponse csrf = objectMapper.readValue(
				csrfAfterLogin.getResponse().getContentAsString(),
				CsrfTokenResponse.class);
		return new SessaoAutenticada(authenticatedSession, csrf);
	}

	private record SessaoAutenticada(MockHttpSession session, CsrfTokenResponse csrf) {
	}
}
