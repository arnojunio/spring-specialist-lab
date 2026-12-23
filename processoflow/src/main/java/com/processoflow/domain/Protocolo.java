package com.processoflow.domain;

public record Protocolo(String numero) {
    public Protocolo {
        if (numero == null || numero.isBlank()) {
            throw new IllegalArgumentException("Número do protocolo não pode ser nulo ou vazio");
        }
    }
}