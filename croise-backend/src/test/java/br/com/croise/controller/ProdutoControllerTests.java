package br.com.croise.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.context.transaction.TestTransaction;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;

import br.com.croise.dto.CsrfTokenResponse;
import br.com.croise.dto.ProdutoCadastroRequest;
import br.com.croise.dto.ProdutoEdicaoRequest;
import br.com.croise.dto.ProdutoRequest;
import br.com.croise.service.ArmazenadorImagens;
import br.com.croise.service.ImagemArmazenada;
import br.com.croise.service.LimpezaImagensPendenteService;

@SpringBootTest(properties = {
		"croise.administradora.nome=Administradora de teste",
		"croise.administradora.email=admin@croise.test",
		"croise.administradora.senha-inicial=senha-de-teste-123",
		"croise.seguranca.cors.origens=http://localhost:4200"
})
@AutoConfigureMockMvc
@Transactional
@Import(ProdutoControllerTests.ArmazenadorImagensTesteConfig.class)
class ProdutoControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private ArmazenadorImagensTeste armazenadorImagens;

	@Autowired
	private LimpezaImagensPendenteService limpezaImagensService;

	@Autowired
	private EntityManager entityManager;

	@BeforeEach
	void limparArmazenadorDeTeste() {
		armazenadorImagens.limpar();
	}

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
				.andExpect(jsonPath("$.imagens[0].url").value("https://images.example/nova/1.jpg"))
				.andExpect(jsonPath("$.imagens[2].url").value("https://images.example/nova/3.jpg"))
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
				.andExpect(jsonPath("$.imagens[0].url").value("https://images.example/atualizada/1.jpg"));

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
	void administratorCanCreateProductWithThreeJpegsAndPersistsCloudinaryIds() throws Exception {
		Long categoriaId = criarCategoria("Tops");
		SessaoCsrf sessao = obterCsrf();
		ProdutoCadastroRequest dados = new ProdutoCadastroRequest(
				"Blusa com fotos",
				"Peça feita sob encomenda.",
				new BigDecimal("39.90"),
				categoriaId,
				false);

		MvcResult resultado = mockMvc.perform(multipart("/api/admin/produtos/com-imagens")
				.file(new MockMultipartFile(
						"dados", "", MediaType.APPLICATION_JSON_VALUE, objectMapper.writeValueAsBytes(dados)))
				.file(new MockMultipartFile("imagens", "principal.jpg", "image/jpeg", jpeg(200_000)))
				.file(new MockMultipartFile("imagens", "detalhe.jpg", "image/jpeg", jpeg(4)))
				.file(new MockMultipartFile("imagens", "costas.jpg", "image/jpeg", jpeg(4)))
				.session(sessao.session())
				.header(sessao.csrf().headerName(), sessao.csrf().token())
				.with(user("admin@croise.test").roles("ADMIN")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.publicado").value(false))
				.andExpect(jsonPath("$.imagens[0].url").value("https://res.cloudinary.test/1.jpg"))
				.andExpect(jsonPath("$.imagens.length()").value(3))
				.andReturn();

		long produtoId = objectMapper.readTree(resultado.getResponse().getContentAsString())
				.get("id")
				.longValue();
		List<String> publicIds = jdbcTemplate.queryForList(
				"SELECT cloudinary_public_id FROM imagem_produto WHERE produto_id = ? ORDER BY ordem",
				String.class,
				produtoId);
		org.junit.jupiter.api.Assertions.assertEquals(List.of("teste-1", "teste-2", "teste-3"), publicIds);
		org.junit.jupiter.api.Assertions.assertEquals(3, armazenadorImagens.quantidadeEnviada());
	}

	@Test
	void uploadRejectsNonJpegAndFilesLargerThanTwoHundredThousandBytes() throws Exception {
		Long categoriaId = criarCategoria("Tops");
		SessaoCsrf sessao = obterCsrf();
		ProdutoCadastroRequest dados = new ProdutoCadastroRequest(
				"Blusa",
				"Descrição",
				new BigDecimal("29.90"),
				categoriaId,
				false);

		mockMvc.perform(multipart("/api/admin/produtos/com-imagens")
				.file(new MockMultipartFile(
						"dados", "", MediaType.APPLICATION_JSON_VALUE, objectMapper.writeValueAsBytes(dados)))
				.file(new MockMultipartFile("imagens", "principal.jpg", "image/jpeg", jpeg(200_001)))
				.file(new MockMultipartFile("imagens", "detalhe.jpg", "image/jpeg", jpeg(4)))
				.file(new MockMultipartFile("imagens", "costas.jpg", "image/jpeg", jpeg(4)))
				.session(sessao.session())
				.header(sessao.csrf().headerName(), sessao.csrf().token())
				.with(user("admin@croise.test").roles("ADMIN")))
				.andExpect(status().isBadRequest());

		mockMvc.perform(multipart("/api/admin/produtos/com-imagens")
				.file(new MockMultipartFile(
						"dados", "", MediaType.APPLICATION_JSON_VALUE, objectMapper.writeValueAsBytes(dados)))
				.file(new MockMultipartFile("imagens", "principal.jpg", "image/jpeg", new byte[] { 1, 2, 3 }))
				.file(new MockMultipartFile("imagens", "detalhe.jpg", "image/jpeg", jpeg(4)))
				.file(new MockMultipartFile("imagens", "costas.jpg", "image/jpeg", jpeg(4)))
				.session(sessao.session())
				.header(sessao.csrf().headerName(), sessao.csrf().token())
				.with(user("admin@croise.test").roles("ADMIN")))
				.andExpect(status().isBadRequest());

		org.junit.jupiter.api.Assertions.assertEquals(0, armazenadorImagens.quantidadeEnviada());
	}

	@Test
	void administratorCanReplaceAndReorderProductImages() throws Exception {
		Long categoriaId = criarCategoria("Tops");
		Long produtoId = inserirProduto("Blusa existente", categoriaId, true);
		List<Long> imageIds = jdbcTemplate.queryForList(
				"SELECT id FROM imagem_produto WHERE produto_id = ? ORDER BY ordem",
				Long.class,
				produtoId);
		jdbcTemplate.update(
				"UPDATE imagem_produto SET cloudinary_public_id = ? WHERE id = ?",
				"imagem-antiga-2",
				imageIds.get(1));
		SessaoCsrf sessao = obterCsrf();
		ProdutoEdicaoRequest dados = new ProdutoEdicaoRequest(
				"Blusa editada",
				"Descrição atualizada.",
				new BigDecimal("45.00"),
				categoriaId,
				true,
				List.of(imageIds.get(1), imageIds.get(0), imageIds.get(2)));

		mockMvc.perform(multipart("/api/admin/produtos/{id}/edicao", produtoId)
				.file(new MockMultipartFile(
						"dados", "", MediaType.APPLICATION_JSON_VALUE, objectMapper.writeValueAsBytes(dados)))
				.file(new MockMultipartFile("imagem0", "substituta.jpg", "image/jpeg", jpeg(4)))
				.session(sessao.session())
				.header(sessao.csrf().headerName(), sessao.csrf().token())
				.with(user("admin@croise.test").roles("ADMIN"))
				.with(request -> {
					request.setMethod("PUT");
					return request;
				}))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nome").value("Blusa editada"))
				.andExpect(jsonPath("$.imagens[0].id").value(imageIds.get(1)))
				.andExpect(jsonPath("$.imagens[0].ordem").value(1))
				.andExpect(jsonPath("$.imagens[0].url").value("https://res.cloudinary.test/1.jpg"))
				.andExpect(jsonPath("$.imagens[1].id").value(imageIds.get(0)))
				.andExpect(jsonPath("$.imagens[1].ordem").value(2));

		org.junit.jupiter.api.Assertions.assertEquals(
				1,
				jdbcTemplate.queryForObject(
						"SELECT count(*) FROM imagem_exclusao_pendente WHERE produto_id = ? AND public_id = ?",
						Integer.class,
						produtoId,
						"imagem-antiga-2"));
	}

	@Test
	void productDeletionRemainsPendingUntilCloudinaryImagesAreRemoved() throws Exception {
		Long categoriaId = criarCategoria("Tops");
		Long produtoId = inserirProduto("Blusa a excluir", categoriaId, true);
		jdbcTemplate.update(
				"UPDATE imagem_produto SET cloudinary_public_id = 'cloud-' || ordem WHERE produto_id = ?",
				produtoId);
		SessaoCsrf sessao = obterCsrf();

		mockMvc.perform(delete("/api/admin/produtos/{id}", produtoId)
				.session(sessao.session())
				.header(sessao.csrf().headerName(), sessao.csrf().token())
				.with(user("admin@croise.test").roles("ADMIN")))
				.andExpect(status().isAccepted())
				.andExpect(jsonPath("$.pendente").value(true));

		org.junit.jupiter.api.Assertions.assertEquals(
				3,
				jdbcTemplate.queryForObject(
						"SELECT count(*) FROM imagem_exclusao_pendente WHERE produto_id = ?",
						Integer.class,
						produtoId));
		mockMvc.perform(get("/api/produtos"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.nome == 'Blusa a excluir')]").isEmpty());
	}

	@Test
	void failedCloudinaryDeletionIsRetriedAndThenRemovesTheProduct() throws Exception {
		Long categoriaId = criarCategoria("Tops");
		Long produtoId = inserirProduto("Blusa com retentativa", categoriaId, true);
		jdbcTemplate.update(
				"UPDATE imagem_produto SET cloudinary_public_id = 'retry-' || ordem WHERE produto_id = ?",
				produtoId);
		SessaoCsrf sessao = obterCsrf();

		mockMvc.perform(delete("/api/admin/produtos/{id}", produtoId)
				.session(sessao.session())
				.header(sessao.csrf().headerName(), sessao.csrf().token())
				.with(user("admin@croise.test").roles("ADMIN")))
				.andExpect(status().isAccepted());

		armazenadorImagens.falharExclusao(true);
		limpezaImagensService.processarPendentes();
		entityManager.flush();
		org.junit.jupiter.api.Assertions.assertEquals(
				3,
				jdbcTemplate.queryForObject(
						"SELECT count(*) FROM imagem_exclusao_pendente WHERE produto_id = ? AND tentativas = 1",
						Integer.class,
						produtoId));
		org.junit.jupiter.api.Assertions.assertEquals(
				1,
				jdbcTemplate.queryForObject(
						"SELECT count(*) FROM produto WHERE id = ? AND exclusao_pendente = TRUE",
						Integer.class,
						produtoId));

		armazenadorImagens.falharExclusao(false);
		jdbcTemplate.update(
				"UPDATE imagem_exclusao_pendente SET proxima_tentativa = CURRENT_TIMESTAMP - INTERVAL '1 minute' "
						+ "WHERE produto_id = ?",
				produtoId);
		entityManager.clear();
		limpezaImagensService.processarPendentes();
		entityManager.flush();

		org.junit.jupiter.api.Assertions.assertEquals(
				0,
				jdbcTemplate.queryForObject(
						"SELECT count(*) FROM imagem_exclusao_pendente WHERE produto_id = ?",
						Integer.class,
						produtoId));
		org.junit.jupiter.api.Assertions.assertEquals(
				0,
				jdbcTemplate.queryForObject(
						"SELECT count(*) FROM produto WHERE id = ?",
						Integer.class,
						produtoId));
		org.junit.jupiter.api.Assertions.assertEquals(3, armazenadorImagens.quantidadeExcluida());
	}

	@Test
	void productWithoutCloudinaryAssetsIsDeletedImmediately() throws Exception {
		Long categoriaId = criarCategoria("Tops");
		Long produtoId = inserirProduto("Blusa local", categoriaId, false);
		SessaoCsrf sessao = obterCsrf();

		mockMvc.perform(delete("/api/admin/produtos/{id}", produtoId)
				.session(sessao.session())
				.header(sessao.csrf().headerName(), sessao.csrf().token())
				.with(user("admin@croise.test").roles("ADMIN")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.pendente").value(false));

		org.junit.jupiter.api.Assertions.assertEquals(
				0,
				jdbcTemplate.queryForObject(
						"SELECT count(*) FROM produto WHERE id = ?",
						Integer.class,
						produtoId));
	}

	@Test
	void multipartProductCreationRequiresAdministratorSession() throws Exception {
		SessaoCsrf sessao = obterCsrf();
		mockMvc.perform(multipart("/api/admin/produtos/com-imagens")
				.session(sessao.session())
				.header(sessao.csrf().headerName(), sessao.csrf().token()))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void removesAlreadyUploadedImagesWhenALaterUploadFails() throws Exception {
		Long categoriaId = criarCategoria("Tops");
		SessaoCsrf sessao = obterCsrf();
		ProdutoCadastroRequest dados = new ProdutoCadastroRequest(
				"Blusa",
				"Descrição",
				new BigDecimal("29.90"),
				categoriaId,
				false);
		armazenadorImagens.falharNaTentativa(2);

		mockMvc.perform(multipart("/api/admin/produtos/com-imagens")
				.file(new MockMultipartFile(
						"dados", "", MediaType.APPLICATION_JSON_VALUE, objectMapper.writeValueAsBytes(dados)))
				.file(new MockMultipartFile("imagens", "principal.jpg", "image/jpeg", jpeg(4)))
				.file(new MockMultipartFile("imagens", "detalhe.jpg", "image/jpeg", jpeg(4)))
				.file(new MockMultipartFile("imagens", "costas.jpg", "image/jpeg", jpeg(4)))
				.session(sessao.session())
				.header(sessao.csrf().headerName(), sessao.csrf().token())
				.with(user("admin@croise.test").roles("ADMIN")))
				.andExpect(status().isBadGateway());

		TestTransaction.flagForRollback();
		TestTransaction.end();
		org.junit.jupiter.api.Assertions.assertEquals(1, armazenadorImagens.quantidadeExcluida());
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

	private byte[] jpeg(int tamanho) {
		byte[] conteudo = new byte[tamanho];
		conteudo[0] = (byte) 0xFF;
		conteudo[1] = (byte) 0xD8;
		conteudo[2] = (byte) 0xFF;
		return conteudo;
	}

	private SessaoAutenticada autenticarAdministradora() throws Exception {
		SessaoCsrf sessaoInicial = obterCsrf();

		MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
				.session(sessaoInicial.session())
				.header(sessaoInicial.csrf().headerName(), sessaoInicial.csrf().token())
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

	private SessaoCsrf obterCsrf() throws Exception {
		MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf"))
				.andExpect(status().isOk())
				.andReturn();
		CsrfTokenResponse csrf = objectMapper.readValue(
				csrfResult.getResponse().getContentAsString(),
				CsrfTokenResponse.class);
		MockHttpSession session = (MockHttpSession) csrfResult.getRequest().getSession(false);
		return new SessaoCsrf(session, csrf);
	}

	private record SessaoCsrf(MockHttpSession session, CsrfTokenResponse csrf) {
	}

	private record SessaoAutenticada(MockHttpSession session, CsrfTokenResponse csrf) {
	}

	@TestConfiguration(proxyBeanMethods = false)
	static class ArmazenadorImagensTesteConfig {

		@Bean
		@Primary
		ArmazenadorImagensTeste armazenadorImagensTeste() {
			return new ArmazenadorImagensTeste();
		}
	}

	static class ArmazenadorImagensTeste implements ArmazenadorImagens {

		private final AtomicInteger enviados = new AtomicInteger();
		private final AtomicInteger excluidos = new AtomicInteger();
		private int tentativaComFalha;
		private boolean falharExclusao;

		@Override
		public ImagemArmazenada armazenar(byte[] conteudo) {
			int sequencia = enviados.incrementAndGet();
			if (sequencia == tentativaComFalha) {
				throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Falha simulada no armazenamento.");
			}
			return new ImagemArmazenada(
					"https://res.cloudinary.test/" + sequencia + ".jpg",
					"teste-" + sequencia);
		}

		@Override
		public void excluir(String publicId) {
			if (falharExclusao) {
				throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Falha simulada ao excluir imagem.");
			}
			excluidos.incrementAndGet();
		}

		void limpar() {
			enviados.set(0);
			excluidos.set(0);
			tentativaComFalha = -1;
			falharExclusao = false;
		}

		void falharNaTentativa(int tentativa) {
			tentativaComFalha = tentativa;
		}

		void falharExclusao(boolean falhar) {
			falharExclusao = falhar;
		}

		int quantidadeEnviada() {
			return enviados.get();
		}

		int quantidadeExcluida() {
			return excluidos.get();
		}
	}
}
