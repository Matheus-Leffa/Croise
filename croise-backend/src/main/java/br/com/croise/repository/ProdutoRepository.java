package br.com.croise.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.croise.entity.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

	@Query("select p from Produto p join fetch p.categoria order by p.nome")
	List<Produto> findAllWithCategoria();

	@Query("select p from Produto p join fetch p.categoria where p.id = :id")
	Optional<Produto> findByIdWithCategoria(@Param("id") Long id);

	@Query("""
			select p from Produto p join fetch p.categoria
			where p.publicado = true
			and p.exclusaoPendente = false
			and lower(p.nome) like lower(concat('%', :busca, '%'))
			order by p.nome
			""")
	List<Produto> buscarPublicados(@Param("busca") String busca);

	@Query("""
			select p from Produto p join fetch p.categoria
			where p.publicado = true
			and p.exclusaoPendente = false
			and lower(p.nome) like lower(concat('%', :busca, '%'))
			and p.categoria.id in :categoriaIds
			order by p.nome
			""")
	List<Produto> buscarPublicadosPorCategorias(
			@Param("busca") String busca,
			@Param("categoriaIds") List<Long> categoriaIds);

	@Query("""
			select p from Produto p join fetch p.categoria
			where p.id = :id and p.publicado = true and p.exclusaoPendente = false
			""")
	Optional<Produto> findPublicadoById(@Param("id") Long id);
}
