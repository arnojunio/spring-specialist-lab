package com.processoflow;

import org.junit.jupiter.api.AfterEach;
import static org.assertj.core.api.Assertions.assertThat;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.processoflow.persistence.entity.MovimentacaoEntity;
import com.processoflow.persistence.entity.ProcessoEntity;
import com.processoflow.persistence.entity.SetorEntity;
import com.processoflow.persistence.repository.ProcessoJpaRepository;
import com.processoflow.persistence.repository.SetorJpaRepository;
import com.processoflow.web.dtos.AbrirProcessoRequest;
import com.processoflow.web.dtos.DeferirProcessoRequest;
import com.processoflow.web.dtos.EncaminharProcessoRequest;
import com.processoflow.web.dtos.IndeferirProcessoRequest;
import com.processoflow.web.dtos.ProcessoResponse;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
public class ProcessoIntegrationTest {
        @Container
        @ServiceConnection
        static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

        @Autowired
        private ProcessoJpaRepository processoJpaRepository;

        @Autowired
        private SetorJpaRepository setorJpaRepository;

        @Autowired
        private TestRestTemplate testRestTemplate;

        @AfterEach
        void tearDown() {
                processoJpaRepository.deleteAll();
                setorJpaRepository.deleteAll();
        }

        @Test
        void shouldCreateProcessSuccessfully() {
                AbrirProcessoRequest request = new AbrirProcessoRequest("123", "Processo de Teste");
                ResponseEntity<ProcessoResponse> response = testRestTemplate.postForEntity("/api/processos", request,
                                ProcessoResponse.class);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
                assertThat(response.getHeaders().getLocation()).isNotNull();
                assertThat(response.getHeaders().getLocation().getPath()).isEqualTo("/api/processos/123");
                assertThat(response.getHeaders().get("X-Correlation-Id").size()).isGreaterThan(0);
        }

        @Test
        void shouldNotCreateProcessoWithInvalidInputData() {
                AbrirProcessoRequest request = new AbrirProcessoRequest(null, null);
                ResponseEntity<ProcessoResponse> response = testRestTemplate.postForEntity("/api/processos", request,
                                ProcessoResponse.class);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                assertThat(response.getHeaders().get("X-Correlation-Id").size()).isGreaterThan(0);
                assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON);
        }

        @Test
        void shouldNotCreateProcessWhenProtocolAlreadyExists() {
                SetorEntity setorEntity = setorJpaRepository
                                .save(new SetorEntity("DTI", "Diretoria de Tecnologia da Informação"));
                processoJpaRepository
                                .save(new ProcessoEntity("123", "Processo de Teste", setorEntity, null, "ABERTO",
                                                Instant.now()));

                AbrirProcessoRequest request = new AbrirProcessoRequest("123", "Processo de Teste");
                ResponseEntity<ProcessoResponse> response = testRestTemplate.postForEntity("/api/processos", request,
                                ProcessoResponse.class);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                assertThat(response.getHeaders().get("X-Correlation-Id").size()).isGreaterThan(0);
                assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON);
        }

        @Test
        void shouldFindCreatedProcessByProtocol() {
                SetorEntity setorEntity = setorJpaRepository
                                .save(new SetorEntity("DTI", "Diretoria de Tecnologia da Informação"));
                processoJpaRepository
                                .save(new ProcessoEntity("123", "Processo de Teste", setorEntity, null, "ABERTO",
                                                Instant.now()));

                ResponseEntity<ProcessoResponse> responseProtocol = testRestTemplate.getForEntity("/api/processos/123",
                                ProcessoResponse.class);

                assertThat(responseProtocol.getStatusCode()).isEqualTo(HttpStatus.OK);
                assertThat(responseProtocol.getHeaders().get("X-Correlation-Id").size()).isGreaterThan(0);
                assertThat(responseProtocol.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_JSON);
        }

        @Test
        void shouldNotFindNonExistentProcess() {
                ResponseEntity<ProcessoResponse> responseProtocol = testRestTemplate.getForEntity("/api/processos/456",
                                ProcessoResponse.class);

                assertThat(responseProtocol.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                assertThat(responseProtocol.getHeaders().get("X-Correlation-Id").size()).isGreaterThan(0);
                assertThat(responseProtocol.getHeaders().getContentType())
                                .isEqualTo(MediaType.APPLICATION_PROBLEM_JSON);
        }

        @Test
        void shouldForwardProcessSuccessfully() {
                SetorEntity setorEntity = setorJpaRepository
                                .save(new SetorEntity("DTI", "Diretoria de Tecnologia da Informação"));
                processoJpaRepository
                                .save(new ProcessoEntity("123", "Processo de Teste", setorEntity, null, "ABERTO",
                                                Instant.now()));
                EncaminharProcessoRequest request = new EncaminharProcessoRequest("DMT", "Fulano de Tal",
                                "Encaminhando");

                ResponseEntity<ProcessoResponse> response = testRestTemplate.postForEntity(
                                "/api/processos/123/encaminhamentos",
                                request,
                                ProcessoResponse.class);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                assertThat(response.getHeaders().get("X-Correlation-Id").size()).isGreaterThan(0);
                assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_JSON);

                var processo = processoJpaRepository.findByNumeroProtocoloComDetalhes("123").orElseThrow();
                assertThat(processo.getSetorAtual().getSigla()).isEqualTo("DMT");
                assertThat(processo.getStatusTipo()).isEqualTo("EM_ANALISE");
                assertThat(processo.getVersion()).isGreaterThan(0L);
                assertThat(processo.getMovimentacoes().size()).isEqualTo(1);
        }

        @Test
        void shouldNotForwardProcessWithInvalidData() {
                SetorEntity setorEntity = setorJpaRepository
                                .save(new SetorEntity("DTI", "Diretoria de Tecnologia da Informação"));
                processoJpaRepository
                                .save(new ProcessoEntity("123", "Processo de Teste", setorEntity, null, "ABERTO",
                                                Instant.now()));
                EncaminharProcessoRequest request = new EncaminharProcessoRequest(null, null, null);
                ResponseEntity<ProblemDetail> response = testRestTemplate.postForEntity(
                                "/api/processos/123/encaminhamentos",
                                request,
                                ProblemDetail.class);

                var errors = (List<?>) response.getBody().getProperties().get("errors");

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON);
                assertThat(response.getBody()).isInstanceOf(ProblemDetail.class);
                assertThat(errors.size()).isEqualTo(3);
        }

        @Test
        void shouldGrantProcessSuccessfully() {
                setupProcessoWithMovimentacoes();

                DeferirProcessoRequest request = new DeferirProcessoRequest("Deferido");

                ResponseEntity<ProcessoResponse> response = testRestTemplate.postForEntity(
                                "/api/processos/123/deferimento",
                                request,
                                ProcessoResponse.class);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                assertThat(response.getHeaders().get("X-Correlation-Id").size()).isGreaterThan(0);
                assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_JSON);

                var processo = processoJpaRepository.findByNumeroProtocoloComDetalhes("123").orElseThrow();
                assertThat(processo.getSetorAtual()).isNull();
                assertThat(processo.getStatusTipo()).isEqualTo("DEFERIDO");
                assertThat(processo.getEncerradoEm()).isNotNull();
                assertThat(processo.getVersion()).isGreaterThan(0L);
                assertThat(processo.getMovimentacoes().size()).isEqualTo(1);
        }

        @Test
        void shouldNotGrantProcessWithOpenedStatus() {
                SetorEntity setorEntity = setorJpaRepository
                                .save(new SetorEntity("DTI", "Diretoria de Tecnologia da Informação"));
                processoJpaRepository
                                .save(new ProcessoEntity("123", "Processo de Teste", setorEntity, null, "ABERTO",
                                                Instant.now()));
                DeferirProcessoRequest request = new DeferirProcessoRequest("Deferido");

                ResponseEntity<ProblemDetail> response = testRestTemplate.postForEntity(
                                "/api/processos/123/deferimento",
                                request,
                                ProblemDetail.class);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
                assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON);
                assertThat(response.getBody()).isInstanceOf(ProblemDetail.class);
        }

        @Test
        void shouldNotGrantProcessWithInvalidData() {
                setupProcessoWithMovimentacoes();

                DeferirProcessoRequest request = new DeferirProcessoRequest(null);

                ResponseEntity<ProblemDetail> response = testRestTemplate.postForEntity(
                                "/api/processos/123/deferimento",
                                request,
                                ProblemDetail.class);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON);
                assertThat(response.getBody()).isInstanceOf(ProblemDetail.class);
        }

        @Test
        void shouldDenyProcessSuccessfully() {
                setupProcessoWithMovimentacoes();

                IndeferirProcessoRequest request = new IndeferirProcessoRequest("Indeferido");

                ResponseEntity<ProcessoResponse> response = testRestTemplate.postForEntity(
                                "/api/processos/123/indeferimento",
                                request,
                                ProcessoResponse.class);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                assertThat(response.getHeaders().get("X-Correlation-Id").size()).isGreaterThan(0);
                assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_JSON);

                var processo = processoJpaRepository.findByNumeroProtocoloComDetalhes("123").orElseThrow();
                assertThat(processo.getSetorAtual()).isNull();
                assertThat(processo.getStatusTipo()).isEqualTo("INDEFERIDO");
                assertThat(processo.getEncerradoEm()).isNotNull();
                assertThat(processo.getVersion()).isGreaterThan(0L);
                assertThat(processo.getMovimentacoes().size()).isEqualTo(1);
        }

        @Test
        void shouldNotDenyProcessWithInvalidData() {
                setupProcessoWithMovimentacoes();

                IndeferirProcessoRequest request = new IndeferirProcessoRequest(null);

                ResponseEntity<ProblemDetail> response = testRestTemplate.postForEntity(
                                "/api/processos/123/indeferimento",
                                request,
                                ProblemDetail.class);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON);
                assertThat(response.getBody()).isInstanceOf(ProblemDetail.class);
        }

        @Test
        void shouldPropagateCorrelationId() {
                HttpHeaders headers = new HttpHeaders();
                headers.set("X-Correlation-Id", "trace-e2e-99");
                AbrirProcessoRequest request = new AbrirProcessoRequest("123", "Processo de Teste");
                HttpEntity<AbrirProcessoRequest> entity = new HttpEntity<>(request, headers);

                ResponseEntity<ProcessoResponse> response = testRestTemplate.postForEntity(
                                "/api/processos", entity, ProcessoResponse.class);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
                assertThat(response.getHeaders().getFirst("X-Correlation-Id")).isEqualTo("trace-e2e-99");
        }

        private void setupProcessoWithMovimentacoes() {
                SetorEntity setorDTI = setorJpaRepository
                                .save(new SetorEntity("DTI", "Diretoria de Tecnologia da Informação"));
                SetorEntity setorDMT = setorJpaRepository
                                .save(new SetorEntity("DMT", "Diretoria de Materiais"));
                ProcessoEntity processoEntity = new ProcessoEntity("123", "Processo de Teste", setorDTI,
                                "Fulano de Tal",
                                "EM_ANALISE", Instant.now());

                processoEntity.adicionarMovimentacao(
                                new MovimentacaoEntity(setorDTI, setorDMT, "Despacho", Instant.now()));

                processoJpaRepository.save(processoEntity);
        }
}
