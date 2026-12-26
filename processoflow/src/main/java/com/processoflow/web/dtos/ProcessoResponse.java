package com.processoflow.web.dtos;

import java.util.List;

import com.processoflow.domain.Aberto;
import com.processoflow.domain.Deferido;
import com.processoflow.domain.EmAnalise;
import com.processoflow.domain.Indeferido;
import com.processoflow.domain.Processo;

public record ProcessoResponse(
        String protocolo,
        String assunto,
        String status,
        String resumoStatus,
        List<MovimentacaoResponse> movimentacoes) {
    public static ProcessoResponse from(Processo processo) {
        String status = switch (processo.getStatus()) {
            case Aberto() -> "ABERTO";
            case EmAnalise(String setorAtual, String responsavel) -> "EM_ANALISE";
            case Deferido(var parecerFinal, var encerradoEm) -> "DEFERIDO";
            case Indeferido(var parecer, var encerradoEm) -> "INDEFERIDO";
        };

        List<MovimentacaoResponse> movimentacoes = processo.getMovimentacoes().stream()
                .map(MovimentacaoResponse::from)
                .toList();

        return new ProcessoResponse(processo.getProtocolo().numero(), processo.getAssunto(), status,
                processo.resumoStatus(), movimentacoes);
    }

}
