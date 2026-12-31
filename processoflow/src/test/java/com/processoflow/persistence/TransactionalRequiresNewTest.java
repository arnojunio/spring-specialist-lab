package com.processoflow.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.processoflow.persistence.entity.ProcessoEntity;
import com.processoflow.persistence.entity.SetorEntity;
import com.processoflow.persistence.repository.AuditoriaOperacaoJpaRepository;
import com.processoflow.persistence.repository.ProcessoJpaRepository;
import com.processoflow.persistence.repository.SetorJpaRepository;
import com.processoflow.persistence.service.TramitacaoTransacionalService;

@SpringBootTest
@Testcontainers
public class TransactionalRequiresNewTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private AuditoriaOperacaoJpaRepository auditoriaRepository;

    @Autowired
    private ProcessoJpaRepository processoJpaRepository;

    @Autowired
    private SetorJpaRepository setorJpaRepository;

    @Autowired
    private TramitacaoTransacionalService tramitacaoService;

    @BeforeEach
    void setup() {
        var setor = setorJpaRepository.save(new SetorEntity("DTI", "Departamento de T.I"));
        ProcessoEntity processo = new ProcessoEntity("2026-001", "abertura", setor,
                "Arno Morais", "EM_ANALISE", Instant.now());
        processoJpaRepository.save(processo);
    }

    @AfterEach
    void cleanup() {
        auditoriaRepository.deleteAll();
        processoJpaRepository.deleteAll();
        setorJpaRepository.deleteAll();
    }

    @Test
    void shouldLogRequiresNewEvenIfParentRollback() {
        assertThrows(IllegalStateException.class,
                () -> tramitacaoService.atualizarAssuntoComFalha("2026-001", "Assunto Novo", true));
        var processo = processoJpaRepository.findByNumeroProtocolo("2026-001").get();
        var auditoria = auditoriaRepository.findByNumeroProtocolo("2026-001").get(0);
        assertThat(processo.getAssunto()).isEqualTo("abertura");
        assertThat(auditoria).isNotNull();
        assertThat(auditoria.getStatus()).isEqualTo("ERRO");
    }

    @Test
    void shouldNotLogIfParentRollback() {
        assertThrows(IllegalStateException.class,
                () -> tramitacaoService.atualizarAssuntoComFalha("2026-001", "Assunto Novo", false));
        var processo = processoJpaRepository.findByNumeroProtocolo("2026-001").get();
        var auditoria = auditoriaRepository.findByNumeroProtocolo("2026-001");
        assertThat(processo.getAssunto()).isEqualTo("abertura");
        assertThat(auditoria).isEmpty();
    }
}
