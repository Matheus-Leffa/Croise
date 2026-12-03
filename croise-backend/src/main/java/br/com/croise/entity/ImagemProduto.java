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

	@Column(name = "cloudinary_public_id", columnDefinition = "text")
	private String cloudinaryPublicId;

	@Column(name = "ordem", nullable = false)
	private short ordem;

	protected ImagemProduto() {
	}

	public ImagemProduto(Long produtoId, String url, short ordem) {
		this(produtoId, url, null, ordem);
	}

	public ImagemProduto(Long produtoId, String url, String cloudinaryPublicId, short ordem) {
		this.produtoId = produtoId;
		this.url = url;
		this.cloudinaryPublicId = cloudinaryPublicId;
		this.ordem = ordem;
	}

	public void atualizarUrl(String url) {
		this.url = url;
		this.cloudinaryPublicId = null;
	}

	public void substituirImagem(String url, String cloudinaryPublicId) {
		this.url = url;
		this.cloudinaryPublicId = cloudinaryPublicId;
	}

	public void atualizarOrdem(short ordem) {
		this.ordem = ordem;
	}

	public Long getId() {
		return id;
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

	public String getCloudinaryPublicId() {
		return cloudinaryPublicId;
	}
}
