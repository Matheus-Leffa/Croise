package br.com.croise.service;

import java.time.OffsetDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.com.croise.entity.ImagemExclusaoPendente;
import br.com.croise.entity.Produto;
import br.com.croise.repository.ImagemExclusaoPendenteRepository;
import br.com.croise.repository.ProdutoRepository;

@Service
public class LimpezaImagensPendenteService {

	private static final Logger LOGGER = LoggerFactory.getLogger(LimpezaImagensPendenteService.class);
	private static final int TAMANHO_MAXIMO_ERRO = 1000;

	private final ImagemExclusaoPendenteRepository imagemExclusaoRepository;
	private final ProdutoRepository produtoRepository;
	private final ArmazenadorImagens armazenadorImagens;

	public LimpezaImagensPendenteService(
			ImagemExclusaoPendenteRepository imagemExclusaoRepository,
			ProdutoRepository produtoRepository,
			ArmazenadorImagens armazenadorImagens) {
		this.imagemExclusaoRepository = imagemExclusaoRepository;
		this.produtoRepository = produtoRepository;
		this.armazenadorImagens = armazenadorImagens;
	}

	@Transactional
	public void agendarExclusao(Long produtoId, String publicId) {
		imagemExclusaoRepository.save(new ImagemExclusaoPendente(produtoId, publicId));
	}

	@Transactional(readOnly = true)
	public boolean temPendencias(Long produtoId) {
		return imagemExclusaoRepository.existsByProdutoId(produtoId);
	}

	@Transactional
	public void processarPendentes() {
		List<Long> ids = imagemExclusaoRepository
				.findTop20ByProximaTentativaLessThanEqualOrderByProximaTentativaAscIdAsc(OffsetDateTime.now())
				.stream()
				.map(ImagemExclusaoPendente::getId)
				.toList();
		for (Long id : ids) {
			processar(id);
		}
	}

	@Transactional
	public void processar(Long id) {
		ImagemExclusaoPendente pendencia = imagemExclusaoRepository.findById(id).orElse(null);
		if (pendencia == null || pendencia.getProximaTentativa().isAfter(OffsetDateTime.now())) {
			return;
		}

		try {
			armazenadorImagens.excluir(pendencia.getPublicId());
			Long produtoId = pendencia.getProdutoId();
			imagemExclusaoRepository.delete(pendencia);
			imagemExclusaoRepository.flush();
			finalizarExclusaoSeConcluida(produtoId);
		} catch (ResponseStatusException exception) {
			String erro = exception.getReason() == null ? "Falha ao excluir imagem no Cloudinary."
					: exception.getReason();
			if (erro.length() > TAMANHO_MAXIMO_ERRO) {
				erro = erro.substring(0, TAMANHO_MAXIMO_ERRO);
			}
			OffsetDateTime proximaTentativa = OffsetDateTime.now().plusMinutes(
					Math.min(1L << Math.min(pendencia.getTentativas(), 10), 1440));
			pendencia.registrarFalha(erro, proximaTentativa);
			LOGGER.warn(
					"Falha ao excluir imagem do Cloudinary para o produto {}. Nova tentativa em {}.",
					pendencia.getProdutoId(),
					proximaTentativa,
					exception);
		}
	}

	private void finalizarExclusaoSeConcluida(Long produtoId) {
		if (imagemExclusaoRepository.existsByProdutoId(produtoId)) {
			return;
		}

		Produto produto = produtoRepository.findById(produtoId).orElse(null);
		if (produto != null && produto.isExclusaoPendente()) {
			produtoRepository.delete(produto);
		}
	}
}
