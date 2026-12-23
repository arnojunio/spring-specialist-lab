package com.processoflow.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class ProcessoTest {

    @Test
    void shouldCreateNewProcessoWithValidData() {
        Protocolo protocolo = new Protocolo("123456789");
        Processo processo = new Processo(protocolo, "Processo 123");
        assertNotNull(processo);
        assertEquals("Processo 123", processo.getAssunto());
        assertEquals(protocolo, processo.getProtocolo());
        assertInstanceOf(Aberto.class, processo.getStatus());
        assertEquals("Em Abertura", processo.resumoStatus());
    }

    @Test
    void shouldNotCreateANewProcessoWithInvalidData() {
        assertThrows(IllegalArgumentException.class, () -> new Processo(null, ""));
    }

    @Test
    void shouldEncaminharProcessoAberto() {
        Processo processo = new Processo(new Protocolo("123456789"), "Processo 123");
        processo.encaminhar("DTI", "Arno Morais", "encaminhando para a DTI");
        assertInstanceOf(EmAnalise.class, processo.getStatus());
        assertTrue(processo.getMovimentacoes().size() == 1);
        assertEquals("Em análise no setor DTI, responsável Arno Morais", processo.resumoStatus());
    }

    @Test
    void shouldNotModifyMovimentacoes() {
        Processo processo = new Processo(new Protocolo("123456789"), "Processo 123");
        processo.encaminhar("DTI", "Arno Morais", "encaminhando para a DTI");
        assertInstanceOf(EmAnalise.class, processo.getStatus());
        assertTrue(processo.getMovimentacoes().size() == 1);
        assertEquals("Em análise no setor DTI, responsável Arno Morais", processo.resumoStatus());
        assertThrows(UnsupportedOperationException.class, () -> processo.getMovimentacoes().clear());

    }

    @Test
    void shouldEncaminharProcessoOutroSetor() {
        Processo processo = new Processo(new Protocolo("123456789"), "Processo 123");
        processo.encaminhar("DTI", "Arno Morais", "encaminhando para a DTI");
        assertInstanceOf(EmAnalise.class, processo.getStatus());
        processo.encaminhar("DMT", "Fábia Rodrigues", "encaminhando para a DMT");
        assertInstanceOf(EmAnalise.class, processo.getStatus());
        assertEquals(2, processo.getMovimentacoes().size());
        var firstMovimentacao = processo.getMovimentacoes().get(0);
        var lastMovimentacao = processo.getMovimentacoes().get(1);
        assertEquals(firstMovimentacao.origem(), "ABERTURA");
        assertEquals(firstMovimentacao.destino(), "DTI");
        assertEquals(lastMovimentacao.origem(), "DTI");
        assertEquals(lastMovimentacao.destino(), "DMT");
    }

    @Test
    void shouldNotEncaminharProcessoNoMesmoSetor() {
        Processo processo = new Processo(new Protocolo("123456789"), "Processo 123");
        processo.encaminhar("DTI", "Arno Morais", "encaminhando para a DTI");
        assertThrows(IllegalStateException.class,
                () -> processo.encaminhar("DTI", "Arno Morais", "encaminhando para a DTI"));
    }

    @Test
    void shoudDeferirProcessoEmAnalise() {
        Processo processo = new Processo(new Protocolo("123456789"), "Processo 123");
        assertInstanceOf(Aberto.class, processo.getStatus());
        processo.encaminhar("DTI", "Arno Morais", "encaminhando para a DTI");
        assertInstanceOf(EmAnalise.class, processo.getStatus());
        processo.deferir("deferindo o processo");
        Deferido status = assertInstanceOf(Deferido.class, processo.getStatus());
        assertEquals("Deferido em " + status.encerradoEm(), processo.resumoStatus());
    }

    @Test
    void shouldNotDeferirProcessoAberto() {
        Processo processo = new Processo(new Protocolo("123456789"), "Processo 123");
        assertInstanceOf(Aberto.class, processo.getStatus());
        assertThrows(IllegalStateException.class, () -> processo.deferir("deferindo o processo"));
    }

    @Test
    void shouldNotDeferirProcessoDeferido() {
        Processo processo = new Processo(new Protocolo("123456789"), "Processo 123");
        assertInstanceOf(Aberto.class, processo.getStatus());
        processo.encaminhar("DTI", "Arno Morais", "encaminhando para a DTI");
        assertInstanceOf(EmAnalise.class, processo.getStatus());
        processo.deferir("deferindo o processo");
        assertInstanceOf(Deferido.class, processo.getStatus());
        assertThrows(IllegalStateException.class, () -> processo.deferir("deferindo o processo novamente"));
    }

    @Test
    void shoudIndeferirProcessoEmAnalise() {
        Processo processo = new Processo(new Protocolo("123456789"), "Processo 123");
        assertInstanceOf(Aberto.class, processo.getStatus());
        processo.encaminhar("DTI", "Arno Morais", "encaminhando para a DTI");
        assertInstanceOf(EmAnalise.class, processo.getStatus());
        processo.indeferir("indeferindo o processo");
        Indeferido status = assertInstanceOf(Indeferido.class, processo.getStatus());
        assertEquals("Indeferido em " + status.encerradoEm(), processo.resumoStatus());
    }

    @Test
    void shouldNotIndeferirProcessoAberto() {
        Processo processo = new Processo(new Protocolo("123456789"), "Processo 123");
        assertInstanceOf(Aberto.class, processo.getStatus());
        assertThrows(IllegalStateException.class, () -> processo.indeferir("indeferindo o processo"));
    }

    @Test
    void shouldNotIndeferirProcessoIndeferido() {
        Processo processo = new Processo(new Protocolo("123456789"), "Processo 123");
        assertInstanceOf(Aberto.class, processo.getStatus());
        processo.encaminhar("DTI", "Arno Morais", "encaminhando para a DTI");
        assertInstanceOf(EmAnalise.class, processo.getStatus());
        processo.indeferir("indeferindo o processo");
        assertInstanceOf(Indeferido.class, processo.getStatus());
        assertThrows(IllegalStateException.class, () -> processo.indeferir("indeferindo o processo novamente"));
    }

    @Test
    void shouldNotUpdateDataIfEncaminharProcessoFails() {
        Processo processo = new Processo(new Protocolo("123456789"), "Processo 123");
        assertThrows(IllegalArgumentException.class, () -> processo.encaminhar("DTI", "Arno Morais", ""));
        assertInstanceOf(Aberto.class, processo.getStatus());
        assertTrue(processo.getMovimentacoes().size() == 0);
    }

    @Test
    void shouldNotEncaminharProcessoFinalizado() {
        Processo processo = new Processo(new Protocolo("123456789"), "Processo 123");
        assertInstanceOf(Aberto.class, processo.getStatus());
        processo.encaminhar("DTI", "Arno Morais", "encaminhando para a DTI");
        assertInstanceOf(EmAnalise.class, processo.getStatus());
        processo.deferir("deferindo o processo");
        assertInstanceOf(Deferido.class, processo.getStatus());
        assertThrows(IllegalStateException.class,
                () -> processo.encaminhar("DTI", "Arno Morais", "encaminhando para a DTI"));
    }
}
