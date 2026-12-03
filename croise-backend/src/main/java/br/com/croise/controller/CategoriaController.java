package br.com.croise.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.croise.dto.CategoriaErroResponse;
import br.com.croise.dto.CategoriaRequest;
import br.com.croise.dto.CategoriaResponse;
import br.com.croise.service.CategoriaComProdutosException;
import br.com.croise.service.CategoriaService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class CategoriaController {

	private final CategoriaService categoriaService;

	public CategoriaController(CategoriaService categoriaService) {
		this.categoriaService = categoriaService;
	}

	@GetMapping("/categorias")
	public List<CategoriaResponse> listar() {
		return categoriaService.listar();
	}

	@PostMapping("/admin/categorias")
	public ResponseEntity<CategoriaResponse> criar(@Valid @RequestBody CategoriaRequest request) {
		CategoriaResponse categoria = categoriaService.criar(request);
		return ResponseEntity.created(URI.create("/api/categorias/" + categoria.id())).body(categoria);
	}

	@PutMapping("/admin/categorias/{id}")
	public CategoriaResponse atualizar(@PathVariable Long id, @Valid @RequestBody CategoriaRequest request) {
		return categoriaService.atualizar(id, request);
	}

	@DeleteMapping("/admin/categorias/{id}")
	public ResponseEntity<Void> excluir(@PathVariable Long id) {
		categoriaService.excluir(id);
		return ResponseEntity.noContent().build();
	}

	@ExceptionHandler(CategoriaComProdutosException.class)
	public ResponseEntity<CategoriaErroResponse> categoriaComProdutos(CategoriaComProdutosException exception) {
		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(new CategoriaErroResponse(exception.getMessage()));
	}
}
