package br.com.croise.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class LimpezaImagensAgendada {

	private final LimpezaImagensPendenteService limpezaImagensService;

	public LimpezaImagensAgendada(LimpezaImagensPendenteService limpezaImagensService) {
		this.limpezaImagensService = limpezaImagensService;
	}

	@Scheduled(fixedDelayString = "${croise.imagens.limpeza.intervalo-ms:60000}")
	public void processarPendentes() {
		limpezaImagensService.processarPendentes();
	}
}
