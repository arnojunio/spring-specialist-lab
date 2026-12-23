package com.processoflow.domain;

import java.time.Instant;

public record Movimentacao(String origem, String destino, String despacho, Instant ocorridaEm) {
    public Movimentacao {
        if (origem == null || origem.isBlank()) {
            throw new IllegalArgumentException("Origem não pode ser nula ou vazia");
        }

        if (destino == null || destino.isBlank()) {
            throw new IllegalArgumentException("Destino não pode ser nulo ou vazio");
        }

        if (despacho == null || despacho.isBlank()) {
            throw new IllegalArgumentException("Despacho não pode ser nulo ou vazio");
        }

        if (ocorridaEm == null) {
            throw new IllegalArgumentException("Data da ocorrência não pode ser nula");
        }
    }
}