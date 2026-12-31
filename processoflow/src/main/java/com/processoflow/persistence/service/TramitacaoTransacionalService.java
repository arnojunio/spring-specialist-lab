package com.processoflow.persistence.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.processoflow.exceptions.ProcessoNotFoundException;
import com.processoflow.persistence.repository.ProcessoJpaRepository;

@Service
public class TramitacaoTransacionalService {
    private final ProcessoJpaRepository processoJpaRepository;

    private final AuditoriaPersistenciaService auditoriaService;

    public TramitacaoTransacionalService(ProcessoJpaRepository processoJpaRepository,
            AuditoriaPersistenciaService service) {
        this.processoJpaRepository = processoJpaRepository;
        this.auditoriaService = service;
    }

    @Transactional
    public void atualizarAssuntoComFalha(
            String numeroProtocolo,
            String novoAssunto,
            boolean usarRequiresNew) {
        try {
            var processo = this.processoJpaRepository.findByNumeroProtocolo(numeroProtocolo).orElseThrow(
                    () -> new ProcessoNotFoundException("Processo não encontrado para o protocolo informado!"));
            processo.setAssunto(novoAssunto);
            this.processoJpaRepository.saveAndFlush(processo);
            throw new IllegalStateException("Falha simulada após alteração");
        } catch (RuntimeException e) {
            if (usarRequiresNew) {
                this.auditoriaService.registrarFalhaComRequiresNew("ALTERAR_ASSUNTO", numeroProtocolo, e.getMessage());
            } else {
                this.auditoriaService.registrarFalhaComRequired("ALTERAR_ASSUNTO", numeroProtocolo, e.getMessage());
            }
            throw e;
        }
    }
}
