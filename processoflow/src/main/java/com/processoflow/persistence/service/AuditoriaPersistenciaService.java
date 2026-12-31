package com.processoflow.persistence.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.processoflow.persistence.entity.AuditoriaOperacaoEntity;
import com.processoflow.persistence.repository.AuditoriaOperacaoJpaRepository;

@Service
public class AuditoriaPersistenciaService {
    private final AuditoriaOperacaoJpaRepository auditoriaOperacaoJpaRepository;

    public AuditoriaPersistenciaService(AuditoriaOperacaoJpaRepository auditoriaOperacaoJpaRepository) {
        this.auditoriaOperacaoJpaRepository = auditoriaOperacaoJpaRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarFalhaComRequiresNew(String operacao, String numeroProtocolo, String detalheErro) {
        auditoriaOperacaoJpaRepository.save(
                new AuditoriaOperacaoEntity(operacao, numeroProtocolo, "ERRO", detalheErro, java.time.Instant.now()));
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void registrarFalhaComRequired(String operacao, String numeroProtocolo, String detalheErro) {
        auditoriaOperacaoJpaRepository.save(
                new AuditoriaOperacaoEntity(operacao, numeroProtocolo, "ERRO", detalheErro, java.time.Instant.now()));
    }
}