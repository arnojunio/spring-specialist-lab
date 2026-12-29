package com.processoflow.persistence.projection;

public record ProcessoResumoProjection(
        String numeroProtocolo,
        String assunto,
        String statusTipo,
        String siglaSetorAtual,
        long totalMovimentacoes) {
}
