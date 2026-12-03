package br.com.croise.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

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

import br.com.croise.dto.CsrfTokenResponse;
import br.com.croise.dto.ProdutoRequest;

@SpringBootTest(properties = {
		"croise.administradora.nome=Administradora de teste",
		"croise.administradora.email=admin@croise.test",
		"croise.administradora.senha-inicial=senha-de-teste-123",
		"croise.seguranca.cors.origens=http://localhost:4200"
})
@AutoConfigureMockMvc
@Transactional
class ProdutoControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void publicSearchCombinesNameAndCategoryFiltersAndHidesUnpublishedProducts() throws Exception {
		Long topsId = criarCategoria("Tops");
		Long vestidosId = criarCategoria("Vestidos");
		inserirProduto("Blusa croche", topsId, true);
		inserirProduto("Vestido croche", vestidosId, true);
		Long unpublishedId = inserirProduto("Blusa privada croche", topsId, false);

		mockMvc.perform(get("/api/produtos")
				.param("busca", "croche")
				.param("categorias", topsId + "," + vestidosId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].nome").value("Blusa croche"))
				.andExpect(jsonPath("$[0].imagemPrincipalUrl").value(
						"https://images.example/Blusa-croche/1.jpg"))
				.andExpect(jsonPath("$[0].descricao").doesNotExist());

		mockMvc.perform(get("/api/produtos/{id}", unpublishedId))
				.andExpect(status().isNotFound());
	}

	@Test
	void administratorCanCreateEditAndUnpublishProduct() throws Exception {
		Long categoriaId = criarCategoria("Tops");
		SessaoAutenticada sessao = autenticarAdministradora();
		ProdutoRequest criacao = produtoRequest(categoriaId, true, "https://images.example/nova");

		MvcResult resultado = mockMvc.perform(post("/api/admin/produtos")
				.session(sessao.session())
				.header(sessao.csrf().headerName(), sessao.csrf().token())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(criacao)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.publicado").value(true))
				.andExpect(jsonPath("$.imagens[0]").value("https://images.example/nova/1.jpg"))
				.andExpect(jsonPath("$.imagens[2]").value("https://images.example/nova/3.jpg"))
				.andReturn();
		long produtoId = objectMapper.readTree(resultado.getResponse().getContentAsString())
				.get("id")
				.longValue();

		mockMvc.perform(put("/api/admin/produtos/{id}", produtoId)
				.session(sessao.session())
				.header(sessao.csrf().headerName(), sessao.csrf().token())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(
						produtoRequest(categoriaId, false, "https://images.example/atualizada"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.publicado").value(false))
				.andExpect(jsonPath("$.imagens[0]").value("https://images.example/atualizada/1.jpg"));

		mockMvc.perform(get("/api/produtos/{id}", produtoId))
				.andExpect(status().isNotFound());
		mockMvc.perform(get("/api/admin/produtos/{id}", produtoId).session(sessao.session()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.publicado").value(false));
	}

	@Test
	void productRequiresExactlyThreeImageUrls() throws Exception {
		Long categoriaId = criarCategoria("Tops");
		SessaoAutenticada sessao = autenticarAdministradora();
		ProdutoRequest request = new ProdutoRequest(
				"Blusa",
				"Descrição",
				new BigDecimal("29.90"),
				categoriaId,
				false,
				List.of("https://images.example/1.jpg", "https://images.example/2.jpg"));

		mockMvc.perform(post("/api/admin/produtos")
				.session(sessao.session())
				.header(sessao.csrf().headerName(), sessao.csrf().token())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isBadRequest());
	}

	@Test
	void productImageUrlsMustUseHttps() throws Exception {
		Long categoriaId = criarCategoria("Tops");
		SessaoAutenticada sessao = autenticarAdministradora();
		ProdutoRequest request = new ProdutoRequest(
				"Blusa",
				"Descrição",
				new BigDecimal("29.90"),
				categoriaId,
				false,
				List.of(
						"https://images.example/1.jpg",
						"http://images.example/2.jpg",
						"https://images.example/3.jpg"));

		mockMvc.perform(post("/api/admin/produtos")
				.session(sessao.session())
				.header(sessao.csrf().headerName(), sessao.csrf().token())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isBadRequest());
	}

	@Test
	void administrativeProductListRequiresAuthentication() throws Exception {
		mockMvc.perform(get("/api/admin/produtos"))
				.andExpect(status().isUnauthorized());
	}

	private Long criarCategoria(String nome) {
		return jdbcTemplate.queryForObject(
				"INSERT INTO categoria (nome) VALUES (?) RETURNING id",
				Long.class,
				nome);
	}

	private Long inserirProduto(String nome, Long categoriaId, boolean publicado) {
		Long produtoId = jdbcTemplate.queryForObject(
				"""
						INSERT INTO produto (nome, descricao, preco, publicado, categoria_id)
						VALUES (?, ?, ?, ?, ?)
						RETURNING id
						""",
				Long.class,
				nome,
				"Descrição de " + nome,
				new BigDecimal("19.90"),
				publicado,
				categoriaId);
		for (short ordem = 1; ordem <= 3; ordem++) {
			jdbcTemplate.update(
					"INSERT INTO imagem_produto (produto_id, url, ordem) VALUES (?, ?, ?)",
					produtoId,
					"https://images.example/" + nome.replace(" ", "-") + "/" + ordem + ".jpg",
					ordem);
		}
		return produtoId;
	}

	private ProdutoRequest produtoRequest(Long categoriaId, boolean publicado, String baseUrl) {
		return new ProdutoRequest(
				"Blusa",
				"Blusa de crochê sob encomenda.",
				new BigDecimal("29.90"),
				categoriaId,
				publicado,
				List.of(baseUrl + "/1.jpg", baseUrl + "/2.jpg", baseUrl + "/3.jpg"));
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
