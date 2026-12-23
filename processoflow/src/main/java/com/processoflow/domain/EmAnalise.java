package com.processoflow.domain;

public record EmAnalise(String setorAtual, String analista) implements StatusProcesso {
    public EmAnalise {
        if (setorAtual == null || setorAtual.isBlank()) {
            throw new IllegalArgumentException("Setor atual não pode ser nulo ou vazio");
        }

        if (analista == null || analista.isBlank()) {
            throw new IllegalArgumentException("Analista não pode ser nulo ou vazio");
        }
    }
}
