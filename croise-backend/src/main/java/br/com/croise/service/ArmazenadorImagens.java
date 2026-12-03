package br.com.croise.service;

public interface ArmazenadorImagens {

	ImagemArmazenada armazenar(byte[] conteudo);

	void excluir(String publicId);
}
