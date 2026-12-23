package com.processoflow.domain;

import java.time.Instant;

public record Deferido(String parecer, Instant encerradoEm) implements StatusProcesso {
    public Deferido {
        if (parecer == null || parecer.isBlank()) {
            throw new IllegalArgumentException("Parecer não pode ser nulo ou vazio");
        }

        if (encerradoEm == null) {
            throw new IllegalArgumentException("Data de encerramento não pode ser nula");
        }
    }
}
