package com.processoflow.domain;

import java.time.Instant;

public record Indeferido(String motivo, Instant encerradoEm) implements StatusProcesso {
    public Indeferido {
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("Motivo não pode ser nulo ou vazio");
        }

        if (encerradoEm == null) {
            throw new IllegalArgumentException("Data de encerramento não pode ser nula");
        }
    }
}
