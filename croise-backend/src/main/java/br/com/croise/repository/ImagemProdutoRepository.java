package br.com.croise.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.croise.entity.ImagemProduto;

public interface ImagemProdutoRepository extends JpaRepository<ImagemProduto, Long> {

	List<ImagemProduto> findAllByProdutoIdOrderByOrdemAsc(Long produtoId);

	List<ImagemProduto> findAllByProdutoIdInOrderByProdutoIdAscOrdemAsc(Collection<Long> produtoIds);
}
