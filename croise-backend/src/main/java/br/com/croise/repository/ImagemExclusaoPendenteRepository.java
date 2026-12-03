package br.com.croise.repository;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.croise.entity.ImagemExclusaoPendente;

public interface ImagemExclusaoPendenteRepository extends JpaRepository<ImagemExclusaoPendente, Long> {

	List<ImagemExclusaoPendente> findTop20ByProximaTentativaLessThanEqualOrderByProximaTentativaAscIdAsc(
			OffsetDateTime agora);

	boolean existsByProdutoId(Long produtoId);
}
