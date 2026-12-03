package br.com.croise.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import br.com.croise.dto.ProdutoAdminResponse;
import br.com.croise.dto.ProdutoCadastroRequest;
import br.com.croise.dto.ProdutoDetalheResponse;
import br.com.croise.dto.ProdutoRequest;
import br.com.croise.dto.ProdutoResumoResponse;
import br.com.croise.entity.Categoria;
import br.com.croise.entity.ImagemProduto;
import br.com.croise.entity.Produto;
import br.com.croise.repository.CategoriaRepository;
import br.com.croise.repository.ImagemProdutoRepository;
import br.com.croise.repository.ProdutoRepository;

@Service
public class ProdutoService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ProdutoService.class);
	private static final int QUANTIDADE_IMAGENS = 3;
	private static final long TAMANHO_MAXIMO_IMAGEM = 100_000;

	private final ProdutoRepository produtoRepository;
	private final ImagemProdutoRepository imagemProdutoRepository;
	private final CategoriaRepository categoriaRepository;
	private final ArmazenadorImagens armazenadorImagens;

	public ProdutoService(
			ProdutoRepository produtoRepository,
			ImagemProdutoRepository imagemProdutoRepository,
			CategoriaRepository categoriaRepository,
			ArmazenadorImagens armazenadorImagens) {
		this.produtoRepository = produtoRepository;
		this.imagemProdutoRepository = imagemProdutoRepository;
		this.categoriaRepository = categoriaRepository;
		this.armazenadorImagens = armazenadorImagens;
	}

	@Transactional(readOnly = true)
	public List<ProdutoAdminResponse> listarParaAdministracao() {
		List<Produto> produtos = produtoRepository.findAllWithCategoria();
		Map<Long, List<String>> imagens = imagensPorProduto(produtos);
		return produtos.stream().map(produto -> respostaAdministrativa(produto, imagens)).toList();
	}

	@Transactional(readOnly = true)
	public ProdutoAdminResponse buscarParaAdministracao(Long id) {
		Produto produto = produtoRepository.findByIdWithCategoria(id)
				.orElseThrow(() -> produtoNaoEncontrado());
		return respostaAdministrativa(produto, imagensPorProduto(List.of(produto)));
	}

	@Transactional
	public ProdutoAdminResponse criar(ProdutoRequest request) {
		Categoria categoria = buscarCategoria(request.categoriaId());
		Produto produto = new Produto(
				request.nome().trim(),
				request.descricao().trim(),
				request.preco(),
				request.publicado(),
				categoria);
		produto = produtoRepository.save(produto);
		salvarImagens(produto.getId(), request.imagens());
		return respostaAdministrativa(produto, imagensPorProduto(List.of(produto)));
	}

	@Transactional
	public ProdutoAdminResponse criarComImagens(ProdutoCadastroRequest request, List<MultipartFile> arquivos) {
		List<byte[]> imagensValidadas = validarImagens(arquivos);
		Categoria categoria = buscarCategoria(request.categoriaId());
		List<ImagemArmazenada> imagensArmazenadas = new ArrayList<>(QUANTIDADE_IMAGENS);

		if (!TransactionSynchronizationManager.isSynchronizationActive()) {
			throw new IllegalStateException("O cadastro com upload exige uma transação ativa.");
		}
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCompletion(int status) {
				if (status != STATUS_COMMITTED) {
					removerImagensArmazenadas(imagensArmazenadas);
				}
			}
		});

		for (byte[] imagem : imagensValidadas) {
			imagensArmazenadas.add(armazenadorImagens.armazenar(imagem));
		}

		Produto produto = new Produto(
				request.nome().trim(),
				request.descricao().trim(),
				request.preco(),
				request.publicado(),
				categoria);
		produto = produtoRepository.save(produto);
		imagemProdutoRepository.saveAll(novasImagensArmazenadas(produto.getId(), imagensArmazenadas));
		Map<Long, List<String>> imagensPorId = Map.of(
				produto.getId(),
				imagensArmazenadas.stream().map(ImagemArmazenada::url).toList());
		return respostaAdministrativa(produto, imagensPorId);
	}

	@Transactional
	public ProdutoAdminResponse atualizar(Long id, ProdutoRequest request) {
		Produto produto = produtoRepository.findByIdWithCategoria(id)
				.orElseThrow(() -> produtoNaoEncontrado());
		Categoria categoria = buscarCategoria(request.categoriaId());
		produto.atualizar(
				request.nome().trim(),
				request.descricao().trim(),
				request.preco(),
				request.publicado(),
				categoria);
		salvarImagens(id, request.imagens());
		return respostaAdministrativa(produtoRepository.save(produto), imagensPorProduto(List.of(produto)));
	}

	@Transactional(readOnly = true)
	public List<ProdutoResumoResponse> listarPublicados(String busca, List<Long> categoriaIds) {
		String termoBusca = busca == null ? "" : busca.trim();
		List<Produto> produtos = categoriaIds == null || categoriaIds.isEmpty()
				? produtoRepository.buscarPublicados(termoBusca)
				: produtoRepository.buscarPublicadosPorCategorias(termoBusca, categoriaIds);
		Map<Long, List<String>> imagens = imagensPorProduto(produtos);
		return produtos.stream()
				.map(produto -> new ProdutoResumoResponse(
						produto.getId(),
						produto.getNome(),
						produto.getPreco(),
						imagensObrigatorias(produto.getId(), imagens).getFirst()))
				.toList();
	}

	@Transactional(readOnly = true)
	public ProdutoDetalheResponse buscarPublicado(Long id) {
		Produto produto = produtoRepository.findPublicadoById(id)
				.orElseThrow(() -> produtoNaoEncontrado());
		Map<Long, List<String>> imagens = imagensPorProduto(List.of(produto));
		return new ProdutoDetalheResponse(
				produto.getId(),
				produto.getNome(),
				produto.getDescricao(),
				produto.getPreco(),
				produto.getCategoria().getId(),
				produto.getCategoria().getNome(),
				imagensObrigatorias(produto.getId(), imagens));
	}

	private Categoria buscarCategoria(Long id) {
		return categoriaRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria não encontrada."));
	}

	private ResponseStatusException produtoNaoEncontrado() {
		return new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado.");
	}

	private void salvarImagens(Long produtoId, List<String> urls) {
		List<ImagemProduto> existentes = imagemProdutoRepository.findAllByProdutoIdOrderByOrdemAsc(produtoId);
		if (existentes.size() == QUANTIDADE_IMAGENS) {
			for (int indice = 0; indice < QUANTIDADE_IMAGENS; indice++) {
				existentes.get(indice).atualizarUrl(urls.get(indice));
			}
			imagemProdutoRepository.saveAll(existentes);
			return;
		}

		imagemProdutoRepository.deleteAll(existentes);
		imagemProdutoRepository.flush();
		imagemProdutoRepository.saveAll(novasImagens(produtoId, urls));
	}

	private List<ImagemProduto> novasImagens(Long produtoId, List<String> urls) {
		List<ImagemProduto> imagens = new ArrayList<>(QUANTIDADE_IMAGENS);
		for (short ordem = 1; ordem <= QUANTIDADE_IMAGENS; ordem++) {
			imagens.add(new ImagemProduto(produtoId, urls.get(ordem - 1), ordem));
		}
		return imagens;
	}

	private List<ImagemProduto> novasImagensArmazenadas(
			Long produtoId,
			List<ImagemArmazenada> imagensArmazenadas) {
		List<ImagemProduto> imagens = new ArrayList<>(QUANTIDADE_IMAGENS);
		for (short ordem = 1; ordem <= QUANTIDADE_IMAGENS; ordem++) {
			ImagemArmazenada imagem = imagensArmazenadas.get(ordem - 1);
			imagens.add(new ImagemProduto(produtoId, imagem.url(), imagem.publicId(), ordem));
		}
		return imagens;
	}

	private List<byte[]> validarImagens(List<MultipartFile> arquivos) {
		if (arquivos == null || arquivos.size() != QUANTIDADE_IMAGENS) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Envie exatamente três imagens JPEG.");
		}

		List<byte[]> imagens = new ArrayList<>(QUANTIDADE_IMAGENS);
		for (MultipartFile arquivo : arquivos) {
			if (arquivo == null || arquivo.isEmpty()) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "As três imagens são obrigatórias.");
			}
			if (arquivo.getSize() > TAMANHO_MAXIMO_IMAGEM) {
				throw new ResponseStatusException(
						HttpStatus.BAD_REQUEST,
						"Cada imagem deve ter no máximo 100.000 bytes.");
			}

			try {
				byte[] conteudo = arquivo.getBytes();
				if (!ehImagemJpeg(conteudo)) {
					throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Envie somente imagens JPEG válidas.");
				}
				imagens.add(conteudo);
			} catch (IOException exception) {
				throw new ResponseStatusException(
						HttpStatus.BAD_REQUEST,
						"Não foi possível ler uma das imagens enviadas.",
						exception);
			}
		}
		return List.copyOf(imagens);
	}

	private boolean ehImagemJpeg(byte[] conteudo) {
		return conteudo.length >= 3
				&& (conteudo[0] & 0xFF) == 0xFF
				&& (conteudo[1] & 0xFF) == 0xD8
				&& (conteudo[2] & 0xFF) == 0xFF;
	}

	private void removerImagensArmazenadas(List<ImagemArmazenada> imagensArmazenadas) {
		for (ImagemArmazenada imagem : imagensArmazenadas) {
			try {
				armazenadorImagens.excluir(imagem.publicId());
			} catch (ResponseStatusException exception) {
				LOGGER.error("Falha ao remover imagem órfã do Cloudinary: {}.", imagem.publicId(), exception);
			}
		}
	}

	private Map<Long, List<String>> imagensPorProduto(Collection<Produto> produtos) {
		if (produtos.isEmpty()) {
			return Map.of();
		}

		List<Long> ids = produtos.stream().map(Produto::getId).toList();
		return imagemProdutoRepository.findAllByProdutoIdInOrderByProdutoIdAscOrdemAsc(ids).stream()
				.collect(Collectors.groupingBy(
						ImagemProduto::getProdutoId,
						LinkedHashMap::new,
						Collectors.mapping(ImagemProduto::getUrl, Collectors.toList())));
	}

	private ProdutoAdminResponse respostaAdministrativa(Produto produto, Map<Long, List<String>> imagens) {
		return new ProdutoAdminResponse(
				produto.getId(),
				produto.getNome(),
				produto.getDescricao(),
				produto.getPreco(),
				produto.getCategoria().getId(),
				produto.getCategoria().getNome(),
				produto.isPublicado(),
				imagensObrigatorias(produto.getId(), imagens));
	}

	private List<String> imagensObrigatorias(Long produtoId, Map<Long, List<String>> imagensPorId) {
		List<String> imagens = imagensPorId.getOrDefault(produtoId, List.of());
		if (imagens.size() != QUANTIDADE_IMAGENS) {
			throw new IllegalStateException("O produto deve possuir exatamente três imagens.");
		}
		return List.copyOf(imagens);
	}
}
