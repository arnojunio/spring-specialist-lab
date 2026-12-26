package com.processoflow.web.dtos;

import java.time.Instant;

import com.processoflow.domain.Movimentacao;

public record MovimentacaoResponse(
        String origem,
        String destino,
        String despacho,
        Instant ocorridaEm) {
    public static MovimentacaoResponse from(Movimentacao movimentacao) {
        return new MovimentacaoResponse(movimentacao.origem(), movimentacao.destino(), movimentacao.despacho(),
                movimentacao.ocorridaEm());
    }
}