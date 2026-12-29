package com.processoflow.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.Instant;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.processoflow.persistence.entity.MovimentacaoEntity;
import com.processoflow.persistence.entity.ProcessoEntity;
import com.processoflow.persistence.entity.SetorEntity;
import com.processoflow.persistence.projection.ProcessoResumoProjection;
import com.processoflow.persistence.repository.ProcessoJpaRepository;
import com.processoflow.persistence.repository.SetorJpaRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
public class ProcessoNPlusOneTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private ProcessoJpaRepository processoRepository;
    @Autowired
    private SetorJpaRepository setorRepository;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private EntityManagerFactory entityManagerFactory;

    private Statistics statistics;

    @BeforeEach
    void setUp() {
        statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        var setorDTI = setorRepository.save(new SetorEntity("DTI", "Diretoria de TI"));
        var setorDMT = setorRepository.save(new SetorEntity("DMT", "Diretoria de Materiais"));

        for (int i = 0; i < 4; i++) {
            var processo = processoRepository
                    .save(new ProcessoEntity("2026-000" + (i + 1), "Abertura de processo xyz", setorDTI,
                            "Arno Morais", "EM_ANALISE", Instant.now()));
            for (int j = 0; j < 2; j++) {
                var movimentacao = new MovimentacaoEntity(setorDTI, setorDMT, "Despacho", Instant.now());
                processo.adicionarMovimentacao(movimentacao);
            }
        }
        processoRepository
                .save(new ProcessoEntity("2026-0005", "Processo sem movimentação", null, "", "ABERTO", Instant.now()));

        entityManager.flush();
        entityManager.clear();
        statistics.clear();
    }

    @Test
    void shoudReproduceNPlusOneIssueFindAll() {
        var processos = processoRepository.findAll();
        for (ProcessoEntity processo : processos) {
            processo.getMovimentacoes().size();
            if (processo.getSetorAtual() != null) {
                processo.getSetorAtual().getSigla();
            }
        }
        assertThat(statistics.getPrepareStatementCount()).isGreaterThan(5L);
    }

    @Test
    void shoudResolveNPlusOneComJoinFetch() {
        var processos = processoRepository.findAllComJoinFetch();
        for (ProcessoEntity processo : processos) {
            processo.getMovimentacoes().size();
            if (processo.getSetorAtual() != null) {
                processo.getSetorAtual().getSigla();
            }
        }
        assertThat(processos.size()).isEqualTo(5);
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1L);
    }

    @Test
    void shoudResolveNPlusOneComEntityGraph() {
        var processos = processoRepository.findAllComEntityGraph();
        for (ProcessoEntity processo : processos) {
            processo.getMovimentacoes().size();
            if (processo.getSetorAtual() != null) {
                processo.getSetorAtual().getSigla();
            }
        }
        assertThat(processos.size()).isEqualTo(5);
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1L);
    }

    @Test
    void shouldResolveNPlusOneProcessoResumoProjectiono() {
        var processos = processoRepository.findAllResumos();
        var processosComMovimentacoes = processos.stream().filter(p -> p.totalMovimentacoes() > 0).toList();
        var processosSemMovimentacoes = processos.stream().filter(p -> p.totalMovimentacoes() == 0).toList();
        for (ProcessoResumoProjection processo : processosComMovimentacoes) {
            assertEquals(2, processo.totalMovimentacoes());
            assertThat(processo.siglaSetorAtual()).isNotNull();
        }
        for (ProcessoResumoProjection processo : processosSemMovimentacoes) {
            assertEquals(0, processo.totalMovimentacoes());
            assertThat(processo.siglaSetorAtual()).isNull();
        }
        assertThat(processos.size()).isEqualTo(5);
        assertThat(processosComMovimentacoes.size()).isEqualTo(4);
        assertThat(processosSemMovimentacoes.size()).isEqualTo(1);
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1L);
    }

}
