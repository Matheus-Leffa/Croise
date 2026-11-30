package br.com.croise;

import java.math.BigDecimal;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
class CroiseBackendApplicationTests {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void contextLoads() {
	}

	@Test
	@Transactional
	void categoryDeletionIsRestrictedWhenProductsExist() {
		Long categoryId = jdbcTemplate.queryForObject(
				"INSERT INTO categoria (nome) VALUES (?) RETURNING id",
				Long.class,
				"Categoria de teste");
		jdbcTemplate.update(
				"INSERT INTO produto (nome, descricao, preco, publicado, categoria_id) VALUES (?, ?, ?, ?, ?)",
				"Produto de teste",
				"Descrição de teste",
				BigDecimal.ONE,
				false,
				categoryId);

		Assertions.assertThrows(
				DataIntegrityViolationException.class,
				() -> jdbcTemplate.update("DELETE FROM categoria WHERE id = ?", categoryId));
	}

}
