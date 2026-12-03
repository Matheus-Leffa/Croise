package br.com.croise.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "imagem_produto")
public class ImagemProduto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "produto_id", nullable = false)
	private Long produtoId;

	@Column(name = "url", nullable = false, columnDefinition = "text")
	private String url;

	@Column(name = "ordem", nullable = false)
	private short ordem;

	protected ImagemProduto() {
	}

	public ImagemProduto(Long produtoId, String url, short ordem) {
		this.produtoId = produtoId;
		this.url = url;
		this.ordem = ordem;
	}

	public void atualizarUrl(String url) {
		this.url = url;
	}

	public Long getProdutoId() {
		return produtoId;
	}

	public String getUrl() {
		return url;
	}

	public short getOrdem() {
		return ordem;
	}
}
