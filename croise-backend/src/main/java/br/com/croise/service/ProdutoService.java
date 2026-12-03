package br.com.croise.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.com.croise.dto.ProdutoAdminResponse;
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

	private static final int QUANTIDADE_IMAGENS = 3;

	private final ProdutoRepository produtoRepository;
	private final ImagemProdutoRepository imagemProdutoRepository;
	private final CategoriaRepository categoriaRepository;

	public ProdutoService(
			ProdutoRepository produtoRepository,
			ImagemProdutoRepository imagemProdutoRepository,
			CategoriaRepository categoriaRepository) {
		this.produtoRepository = produtoRepository;
		this.imagemProdutoRepository = imagemProdutoRepository;
		this.categoriaRepository = categoriaRepository;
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
