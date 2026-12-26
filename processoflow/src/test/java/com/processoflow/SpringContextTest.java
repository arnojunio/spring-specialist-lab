package com.processoflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import com.processoflow.config.AppConfig;
import com.processoflow.domain.Aberto;
import com.processoflow.domain.Deferido;
import com.processoflow.domain.EmAnalise;
import com.processoflow.domain.Protocolo;
import com.processoflow.exceptions.ProcessoNotFoundException;
import com.processoflow.exceptions.ProtocoloDuplicadoException;
import com.processoflow.service.ProcessoService;

public class SpringContextTest {
    private AnnotationConfigApplicationContext context;
    private ProcessoService processoService;

    @BeforeEach
    void setUp() {
        this.context = new AnnotationConfigApplicationContext(AppConfig.class);
        this.processoService = this.context.getBean(ProcessoService.class);
    }

    @AfterEach
    void tearDown() {
        this.context.close();
    }

    @Test
    void shoudExecuteCompleteFlow() {
        this.processoService.abrir("123", "Adicional de qualificação");
        Protocolo protocolo = new Protocolo("123");
        var processo = this.processoService.buscarPorProtocolo(protocolo);

        assertTrue(processo.isPresent());
        assertInstanceOf(Aberto.class, processo.get().getStatus());

        this.processoService.encaminhar(protocolo.numero(), "DTI", "Arno Morais", "Encaminhando para DTI");
        assertInstanceOf(EmAnalise.class, processo.get().getStatus());

        this.processoService.deferir(protocolo.numero(), "Deferido");
        assertInstanceOf(Deferido.class, processo.get().getStatus());
        assertEquals(1, processo.get().getMovimentacoes().size());
    }

    @Test
    void shoudNotOpenDuplicatedProtocolo() {
        Protocolo protocolo = new Protocolo("123");
        this.processoService.abrir("123", "Adicional de qualificação");
        var processo = this.processoService.buscarPorProtocolo(protocolo);
        assertTrue(processo.isPresent());
        assertThrows(ProtocoloDuplicadoException.class,
                () -> this.processoService.abrir("123", "Adicional de qualificação"));
    }

    @Test
    void shoudNotEncaminharProtocoloInexistente() {
        assertThrows(ProcessoNotFoundException.class,
                () -> this.processoService.encaminhar("123", "DTI", "Arno Morais",
                        "Encaminhando para DTI"));
    }

    @Test
    void shoudReturnSameInstanceOfBeans() {
        var processoService1 = this.context.getBean(ProcessoService.class);
        var processoService2 = this.context.getBean(ProcessoService.class);
        assertSame(processoService1, processoService2);
    }
}
