package com.processoflow.aop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import com.processoflow.config.AppConfig;
import com.processoflow.domain.Protocolo;
import com.processoflow.exceptions.ProcessoNotFoundException;
import com.processoflow.service.ProcessoService;

public class AuditoriaAspectTest {
    private AnnotationConfigApplicationContext context;
    private AuditoriaStore store;
    private ProcessoService processoService;

    @BeforeEach
    public void setup() {
        context = new AnnotationConfigApplicationContext(AppConfig.class);
        store = context.getBean(AuditoriaStore.class);
        processoService = context.getBean(ProcessoService.class);
    }

    @AfterEach
    public void teardown() {
        context.close();
    }

    @Test
    public void isProcessoServiceBeanAOPProxy() {
        assertTrue(AopUtils.isAopProxy(processoService));
        assertTrue(context.isSingleton("processoService"));
    }

    @Test
    public void deveAuditarOperacaoSucesso() {
        this.processoService.abrir("123", "Adicional de qualificação");
        Protocolo protocolo = new Protocolo("123");
        this.processoService.encaminhar(protocolo.numero(), "DTI", "Arno Morais", "Encaminhando para DTI");
        this.processoService.deferir(protocolo.numero(), "Deferido");
        assertEquals(3, this.store.listarTodos().size());
        assertTrue(this.store.listarTodos().stream().anyMatch(a -> a.operacao().equals("ABRIR_PROCESSO")));
        assertTrue(this.store.listarTodos().stream().anyMatch(a -> a.metodo().equals("abrir")));
        assertTrue(this.store.listarTodos().stream().allMatch(a -> a.status().equals(StatusAuditoria.SUCESSO)));
        assertTrue(this.store.listarTodos().stream().allMatch(a -> a.duracaoMs() >= 0));
        assertTrue(this.store.listarTodos().stream().allMatch(a -> a.ocorridoEm() != null));
    }

    @Test
    public void deveAuditarOperacaoComErro() {
        assertThrows(ProcessoNotFoundException.class,
                () -> this.processoService.encaminhar("123", "DTI", "Arno Morais",
                        "Encaminhando para DTI"));
        assertEquals(1, this.store.listarTodos().size());
        assertTrue(this.store.listarTodos().stream().anyMatch(a -> a.operacao().equals("ENCAMINHAR_PROCESSO")));
        assertTrue(this.store.listarTodos().stream().anyMatch(a -> a.metodo().equals("encaminhar")));
        assertTrue(this.store.listarTodos().stream().anyMatch(a -> a.status().equals(StatusAuditoria.ERRO)));
        assertTrue(this.store.listarTodos().stream()
                .anyMatch(a -> a.detalheErro().contains("Processo não encontrado")));
    }

    @Test
    public void shouldNotAuditMethodWithoutAnnotation() {
        var processo = this.processoService.buscarPorProtocolo(new Protocolo("123"));
        assertTrue(processo.isEmpty());
        assertTrue(this.store.listarTodos().isEmpty());
    }
}
