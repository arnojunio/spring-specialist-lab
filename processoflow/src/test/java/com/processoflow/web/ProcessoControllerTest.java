package com.processoflow.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import java.util.Optional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.processoflow.domain.Processo;
import com.processoflow.domain.Protocolo;
import com.processoflow.exceptions.ProtocoloDuplicadoException;
import com.processoflow.persistence.entity.ProcessoEntity;
import com.processoflow.service.ProcessoService;
import com.processoflow.web.dtos.AbrirProcessoRequest;
import com.processoflow.web.dtos.DeferirProcessoRequest;
import com.processoflow.web.dtos.EncaminharProcessoRequest;
import com.processoflow.web.dtos.IndeferirProcessoRequest;

import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

@WebMvcTest(ProcessoController.class)
public class ProcessoControllerTest {
        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @MockitoBean
        private ProcessoService processoService;

        @Test
        void shouldCreateProcessSuccessfully() throws Exception {
                AbrirProcessoRequest request = new AbrirProcessoRequest("123", "Processo de Teste");
                Protocolo protocolo = new Protocolo("123");
                Processo processo = new Processo(protocolo, "Processo de Teste");
                when(processoService.buscarPorProtocolo(protocolo)).thenReturn(Optional.of(processo));

                mockMvc.perform(post("/api/processos")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(header().string("Location", "http://localhost/api/processos/123"))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.protocolo").value("123"))
                                .andExpect(jsonPath("$.status").value("ABERTO"));

                verify(processoService).abrir("123", "Processo de Teste");
        }

        @Test
        void shouldNotCreateProcessoWithInvalidInputData() throws Exception {
                AbrirProcessoRequest request = new AbrirProcessoRequest("", "");

                mockMvc.perform(post("/api/processos")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest())
                                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                                .andExpect(jsonPath("$.errors").isNotEmpty());

                verifyNoInteractions(processoService);
        }

        @Test
        void shouldNotCreateProcessWhenProtocolAlreadyExists() throws Exception {
                AbrirProcessoRequest request = new AbrirProcessoRequest("123", "Processo de Teste");
                doThrow(new ProtocoloDuplicadoException("Já existe um protocolo com este número!"))
                                .when(processoService).abrir("123", "Processo de Teste");

                mockMvc.perform(post("/api/processos")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isConflict())
                                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                                .andExpect(jsonPath("$.title").value("Protocolo duplicado"))
                                .andExpect(jsonPath("$.status").value(409));
        }

        @Test
        void shouldFindCreatedProcessByProtocol() throws Exception {
                Protocolo protocolo = new Protocolo("123");
                Processo processo = new Processo(protocolo, "Processo de Teste");
                when(processoService.buscarPorProtocolo(protocolo)).thenReturn(Optional.of(processo));

                mockMvc.perform(get("/api/processos/123"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.protocolo").value("123"))
                                .andExpect(jsonPath("$.status").value("ABERTO"));

                verify(processoService).buscarPorProtocolo(protocolo);
        }

        @Test
        void shouldNotFindNonExistentProcess() throws Exception {
                when(processoService.buscarPorProtocolo(any(Protocolo.class))).thenReturn(Optional.empty());

                mockMvc.perform(get("/api/processos/123"))
                                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                                .andExpect(status().isNotFound());
        }

        @Test
        void shouldForwardProcessSuccessfully() throws Exception {
                EncaminharProcessoRequest request = new EncaminharProcessoRequest("DTI", "Fulano de Tal",
                                "Encaminhando");
                Protocolo protocolo = new Protocolo("123");
                Processo processo = new Processo(protocolo, "Processo de Teste");
                processo.encaminhar("DTI", "Fulano de Tal", "Encaminhando");
                when(processoService.buscarPorProtocolo(protocolo)).thenReturn(Optional.of(processo));
                mockMvc.perform(post("/api/processos/123/encaminhamentos")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.protocolo").value("123"))
                                .andExpect(jsonPath("$.status").value("EM_ANALISE"));

                verify(processoService).encaminhar("123", "DTI", "Fulano de Tal", "Encaminhando");
        }

        @Test
        void shouldNotForwardProcessWithInvalidData() throws Exception {
                EncaminharProcessoRequest request = new EncaminharProcessoRequest("", "", "");
                mockMvc.perform(post("/api/processos/123/encaminhamentos")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest())
                                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                                .andExpect(jsonPath("$.errors").isNotEmpty());

                verifyNoInteractions(processoService);
        }

        @Test
        void shouldGrantProcessSuccessfully() throws Exception {
                DeferirProcessoRequest request = new DeferirProcessoRequest("Deferido");
                Protocolo protocolo = new Protocolo("123");
                Processo processo = new Processo(protocolo, "Processo de Teste");
                processo.encaminhar("DTI", "Fulano de Tal", "Encaminhando");
                processo.deferir("Deferido");
                when(processoService.buscarPorProtocolo(protocolo)).thenReturn(Optional.of(processo));
                mockMvc.perform(post("/api/processos/123/deferimento")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.protocolo").value("123"))
                                .andExpect(jsonPath("$.status").value("DEFERIDO"));

                verify(processoService).deferir("123", "Deferido");
        }

        @Test
        void shouldNotGrantProcessWithInvalidData() throws Exception {
                DeferirProcessoRequest request = new DeferirProcessoRequest("");
                mockMvc.perform(post("/api/processos/123/deferimento")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest())
                                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                                .andExpect(jsonPath("$.errors").isNotEmpty());

                verifyNoInteractions(processoService);
        }

        @Test
        void shouldDenyProcessSuccessfully() throws Exception {
                IndeferirProcessoRequest request = new IndeferirProcessoRequest("Indeferido");
                Protocolo protocolo = new Protocolo("123");
                Processo processo = new Processo(protocolo, "Processo de Teste");
                processo.encaminhar("DTI", "Fulano de Tal", "Encaminhando");
                processo.indeferir("Indeferido");
                when(processoService.buscarPorProtocolo(protocolo)).thenReturn(Optional.of(processo));
                mockMvc.perform(post("/api/processos/123/indeferimento")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.protocolo").value("123"))
                                .andExpect(jsonPath("$.status").value("INDEFERIDO"));

                verify(processoService).indeferir("123", "Indeferido");
        }

        @Test
        void shouldNotDenyProcessWithInvalidData() throws Exception {
                IndeferirProcessoRequest request = new IndeferirProcessoRequest("");
                mockMvc.perform(post("/api/processos/123/indeferimento")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest())
                                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                                .andExpect(jsonPath("$.errors").isNotEmpty());

                verifyNoInteractions(processoService);
        }

        @Test
        void shouldFallbackAnyMethodToGenericExceptionHandler() throws Exception {
                mockMvc.perform(patch("/api/processos/123"))
                                .andExpect(status().isMethodNotAllowed())
                                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                                .andExpect(jsonPath("$.title").value("Method Not Allowed"));

                verifyNoInteractions(processoService);
        }

        @Test
        void shouldThrowOptimisticLockException() throws Exception {
                EncaminharProcessoRequest request = new EncaminharProcessoRequest("DTI", "Fulano de Tal",
                                "Encaminhando");
                doThrow(new ObjectOptimisticLockingFailureException(ProcessoEntity.class, 1L)).when(processoService)
                                .encaminhar("123", "DTI", "Fulano de Tal", "Encaminhando");

                mockMvc.perform(post("/api/processos/123/encaminhamentos")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isConflict())
                                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                                .andExpect(jsonPath("$.title").value("Conflito de concorrência"));
        }
}