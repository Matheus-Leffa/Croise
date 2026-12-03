package br.com.croise.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.com.croise.dto.CategoriaRequest;
import br.com.croise.dto.CategoriaResponse;
import br.com.croise.entity.Categoria;
import br.com.croise.repository.CategoriaRepository;

@Service
public class CategoriaService {

	private final CategoriaRepository categoriaRepository;
	private final JdbcTemplate jdbcTemplate;

	public CategoriaService(CategoriaRepository categoriaRepository, JdbcTemplate jdbcTemplate) {
		this.categoriaRepository = categoriaRepository;
		this.jdbcTemplate = jdbcTemplate;
	}

	@Transactional(readOnly = true)
	public List<CategoriaResponse> listar() {
		return categoriaRepository.findAllByOrderByNomeAsc().stream()
				.map(this::resposta)
				.toList();
	}

	@Transactional
	public CategoriaResponse criar(CategoriaRequest request) {
		Categoria categoria = new Categoria(request.nome().trim(), request.descricao());
		return resposta(categoriaRepository.save(categoria));
	}

	@Transactional
	public CategoriaResponse atualizar(Long id, CategoriaRequest request) {
		Categoria categoria = buscarPorId(id);
		categoria.atualizar(request.nome().trim(), request.descricao());
		return resposta(categoriaRepository.save(categoria));
	}

	@Transactional
	public void excluir(Long id) {
		Categoria categoria = buscarPorId(id);
		boolean possuiProdutos = Boolean.TRUE.equals(jdbcTemplate.queryForObject(
				"SELECT EXISTS (SELECT 1 FROM produto WHERE categoria_id = ?)",
				Boolean.class,
				id));
		if (possuiProdutos) {
			throw new CategoriaComProdutosException();
		}

		try {
			categoriaRepository.delete(categoria);
			categoriaRepository.flush();
		} catch (DataIntegrityViolationException exception) {
			throw new CategoriaComProdutosException();
		}
	}

	private Categoria buscarPorId(Long id) {
		return categoriaRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria não encontrada."));
	}

	private CategoriaResponse resposta(Categoria categoria) {
		return new CategoriaResponse(categoria.getId(), categoria.getNome(), categoria.getDescricao());
	}
}
