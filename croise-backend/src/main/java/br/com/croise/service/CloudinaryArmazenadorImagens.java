package br.com.croise.service;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

@Service
public class CloudinaryArmazenadorImagens implements ArmazenadorImagens {

	private static final Logger LOGGER = LoggerFactory.getLogger(CloudinaryArmazenadorImagens.class);
	private static final String PASTA_PRODUTOS = "croise/produtos";

	private final String cloudName;
	private final String apiKey;
	private final String apiSecret;

	public CloudinaryArmazenadorImagens(
			@Value("${croise.imagens.cloudinary.cloud-name}") String cloudName,
			@Value("${croise.imagens.cloudinary.api-key}") String apiKey,
			@Value("${croise.imagens.cloudinary.api-secret}") String apiSecret) {
		this.cloudName = cloudName;
		this.apiKey = apiKey;
		this.apiSecret = apiSecret;
	}

	@Override
	public ImagemArmazenada armazenar(byte[] conteudo) {
		Cloudinary cloudinary = criarCliente();
		try {
			Map<?, ?> resposta = cloudinary.uploader().upload(conteudo, ObjectUtils.asMap(
					"folder", PASTA_PRODUTOS,
					"public_id", UUID.randomUUID().toString(),
					"overwrite", false,
					"resource_type", "image"));
			Object url = resposta.get("secure_url");
			Object publicId = resposta.get("public_id");
			if (!(url instanceof String urlSegura)
					|| !urlSegura.startsWith("https://")
					|| !(publicId instanceof String identificador)) {
				LOGGER.error("Cloudinary retornou dados incompletos ao armazenar uma imagem.");
				throw new ResponseStatusException(
						HttpStatus.BAD_GATEWAY,
						"Não foi possível confirmar o armazenamento das imagens.");
			}
			return new ImagemArmazenada(urlSegura, identificador);
		} catch (IOException exception) {
			LOGGER.error("Falha ao enviar imagem ao Cloudinary.", exception);
			throw new ResponseStatusException(
					HttpStatus.BAD_GATEWAY,
					"Não foi possível enviar as imagens ao serviço de armazenamento.",
					exception);
		}
	}

	@Override
	public void excluir(String publicId) {
		Cloudinary cloudinary = criarCliente();
		try {
			Map<?, ?> resposta = cloudinary.uploader().destroy(publicId, ObjectUtils.asMap(
					"resource_type", "image",
					"type", "upload",
					"invalidate", true));
			Object resultado = resposta.get("result");
			if (!"ok".equals(resultado) && !"not found".equals(resultado)) {
				LOGGER.error("Cloudinary não confirmou a exclusão da imagem {}.", publicId);
				throw new ResponseStatusException(
						HttpStatus.BAD_GATEWAY,
						"Não foi possível remover uma imagem do serviço de armazenamento.");
			}
		} catch (IOException exception) {
			LOGGER.error("Falha ao remover imagem {} do Cloudinary.", publicId, exception);
			throw new ResponseStatusException(
					HttpStatus.BAD_GATEWAY,
					"Não foi possível remover uma imagem do serviço de armazenamento.",
					exception);
		}
	}

	private Cloudinary criarCliente() {
		if (cloudName.isBlank() || apiKey.isBlank() || apiSecret.isBlank()) {
			throw new ResponseStatusException(
					HttpStatus.SERVICE_UNAVAILABLE,
					"Configure as credenciais do Cloudinary no backend para enviar imagens.");
		}
		return new Cloudinary(ObjectUtils.asMap(
				"cloud_name", cloudName,
				"api_key", apiKey,
				"api_secret", apiSecret,
				"secure", true));
	}
}
