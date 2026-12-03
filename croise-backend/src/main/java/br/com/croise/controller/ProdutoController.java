package br.com.croise.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import br.com.croise.dto.ProdutoAdminResponse;
import br.com.croise.dto.ProdutoCadastroRequest;
import br.com.croise.dto.ProdutoDetalheResponse;
import br.com.croise.dto.ProdutoRequest;
import br.com.croise.dto.ProdutoResumoResponse;
import br.com.croise.service.ProdutoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class ProdutoController {

	private final ProdutoService produtoService;

	public ProdutoController(ProdutoService produtoService) {
		this.produtoService = produtoService;
	}

	@GetMapping("/produtos")
	public List<ProdutoResumoResponse> listarPublicados(
			@RequestParam(required = false) String busca,
			@RequestParam(required = false) List<Long> categorias) {
		return produtoService.listarPublicados(busca, categorias);
	}

	@GetMapping("/produtos/{id}")
	public ProdutoDetalheResponse buscarPublicado(@PathVariable Long id) {
		return produtoService.buscarPublicado(id);
	}

	@GetMapping("/admin/produtos")
	public List<ProdutoAdminResponse> listarParaAdministracao() {
		return produtoService.listarParaAdministracao();
	}

	@GetMapping("/admin/produtos/{id}")
	public ProdutoAdminResponse buscarParaAdministracao(@PathVariable Long id) {
		return produtoService.buscarParaAdministracao(id);
	}

	@PostMapping("/admin/produtos")
	public ResponseEntity<ProdutoAdminResponse> criar(@Valid @RequestBody ProdutoRequest request) {
		ProdutoAdminResponse produto = produtoService.criar(request);
		return ResponseEntity.created(URI.create("/api/admin/produtos/" + produto.id())).body(produto);
	}

	@PostMapping(value = "/admin/produtos/com-imagens", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ProdutoAdminResponse> criarComImagens(
			@Valid @RequestPart("dados") ProdutoCadastroRequest request,
			@RequestPart("imagens") List<MultipartFile> imagens) {
		ProdutoAdminResponse produto = produtoService.criarComImagens(request, imagens);
		return ResponseEntity.created(URI.create("/api/admin/produtos/" + produto.id())).body(produto);
	}

	@PutMapping("/admin/produtos/{id}")
	public ProdutoAdminResponse atualizar(
			@PathVariable Long id,
			@Valid @RequestBody ProdutoRequest request) {
		return produtoService.atualizar(id, request);
	}
}
