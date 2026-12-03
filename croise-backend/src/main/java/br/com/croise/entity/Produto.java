package br.com.croise.entity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "produto")
public class Produto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "nome", nullable = false, columnDefinition = "text")
	private String nome;

	@Column(name = "descricao", nullable = false, columnDefinition = "text")
	private String descricao;

	@Column(name = "preco", nullable = false)
	private BigDecimal preco;

	@Column(name = "publicado", nullable = false)
	private boolean publicado;

	@Column(name = "exclusao_pendente", nullable = false)
	private boolean exclusaoPendente;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "categoria_id", nullable = false)
	private Categoria categoria;

	@CreationTimestamp
	@Column(name = "criado_em", nullable = false, updatable = false)
	private OffsetDateTime criadoEm;

	@UpdateTimestamp
	@Column(name = "atualizado_em", nullable = false)
	private OffsetDateTime atualizadoEm;

	protected Produto() {
	}

	public Produto(String nome, String descricao, BigDecimal preco, boolean publicado, Categoria categoria) {
		this.nome = nome;
		this.descricao = descricao;
		this.preco = preco;
		this.publicado = publicado;
		this.categoria = categoria;
	}

	public void atualizar(String nome, String descricao, BigDecimal preco, boolean publicado, Categoria categoria) {
		this.nome = nome;
		this.descricao = descricao;
		this.preco = preco;
		this.publicado = publicado;
		this.categoria = categoria;
	}

	public void marcarExclusaoPendente() {
		this.exclusaoPendente = true;
	}

	public Long getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}

	public String getDescricao() {
		return descricao;
	}

	public BigDecimal getPreco() {
		return preco;
	}

	public boolean isPublicado() {
		return publicado;
	}

	public boolean isExclusaoPendente() {
		return exclusaoPendente;
	}

	public Categoria getCategoria() {
		return categoria;
	}
}
