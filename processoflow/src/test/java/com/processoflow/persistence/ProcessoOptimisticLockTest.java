package com.processoflow.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertThrows;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.processoflow.persistence.entity.ProcessoEntity;
import com.processoflow.persistence.entity.SetorEntity;
import com.processoflow.persistence.repository.ProcessoJpaRepository;
import com.processoflow.persistence.repository.SetorJpaRepository;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@Transactional(propagation = Propagation.NOT_SUPPORTED)
public class ProcessoOptimisticLockTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private ProcessoJpaRepository processoRepository;
    @Autowired
    private SetorJpaRepository setorRepository;

    @BeforeEach
    void setUp() {
        var setor1 = setorRepository.save(new SetorEntity("DTI", "Departamento de T.I"));
        ProcessoEntity processo = new ProcessoEntity("2026-001", "Abertura de processo xyz", setor1,
                "Arno Morais", "EM_ANALISE", Instant.now());
        processoRepository.save(processo);
    }

    @AfterEach
    void tearDown() {
        processoRepository.deleteAll();
        setorRepository.deleteAll();
    }

    @Test
    void shouldIncrementVersionWhenUpdateProcess() {
        var processo = processoRepository.findByNumeroProtocolo("2026-001").get();
        processo.setAnalistaAtual("Another analyst");
        var saved = processoRepository.saveAndFlush(processo);
        assertThat(saved.getVersion()).isEqualTo(1L);
        assertThat(saved.getAnalistaAtual()).isEqualTo("Another analyst");
    }

    @Test
    void shouldThrowOptimisticLockExceptionWhenUpdateProcessAtSameTime() {
        var copyA = processoRepository.findByNumeroProtocolo("2026-001").get();
        var copyB = processoRepository.findByNumeroProtocolo("2026-001").get();
        copyA.setAnalistaAtual("Another analyst");
        var savedA = processoRepository.saveAndFlush(copyA);
        copyB.setAnalistaAtual("Another analyst 2");
        assertThrows(ObjectOptimisticLockingFailureException.class, () -> processoRepository.saveAndFlush(copyB));
        assertThat(savedA.getVersion()).isEqualTo(1L);
    }
}
