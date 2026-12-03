package br.com.croise.entity;

import java.time.OffsetDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "imagem_exclusao_pendente")
public class ImagemExclusaoPendente {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "produto_id", nullable = false)
	private Long produtoId;

	@Column(name = "public_id", nullable = false, columnDefinition = "text")
	private String publicId;

	@Column(name = "tentativas", nullable = false)
	private int tentativas;

	@Column(name = "proxima_tentativa", nullable = false)
	private OffsetDateTime proximaTentativa;

	@Column(name = "ultimo_erro", columnDefinition = "text")
	private String ultimoErro;

	@CreationTimestamp
	@Column(name = "criado_em", nullable = false, updatable = false)
	private OffsetDateTime criadoEm;

	protected ImagemExclusaoPendente() {
	}

	public ImagemExclusaoPendente(Long produtoId, String publicId) {
		this.produtoId = produtoId;
		this.publicId = publicId;
		this.proximaTentativa = OffsetDateTime.now();
	}

	public void registrarFalha(String erro, OffsetDateTime proximaTentativa) {
		this.tentativas++;
		this.ultimoErro = erro;
		this.proximaTentativa = proximaTentativa;
	}

	public Long getId() {
		return id;
	}

	public Long getProdutoId() {
		return produtoId;
	}

	public String getPublicId() {
		return publicId;
	}

	public int getTentativas() {
		return tentativas;
	}

	public OffsetDateTime getProximaTentativa() {
		return proximaTentativa;
	}
}
