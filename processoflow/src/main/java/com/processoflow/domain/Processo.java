package com.processoflow.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Processo {
    private final Protocolo protocolo;
    private final String assunto;
    private StatusProcesso status;
    private final List<Movimentacao> movimentacoes;

    private Processo(Protocolo protocolo, String assunto, StatusProcesso status, List<Movimentacao> movimentacoes) {
        this.protocolo = protocolo;
        this.assunto = assunto;
        this.status = status;
        this.movimentacoes = new ArrayList<>(movimentacoes);
    }

    public static Processo reconstituir(Protocolo protocolo, String assunto, StatusProcesso status,
            List<Movimentacao> movimentacoes) {
        Objects.requireNonNull(protocolo);
        Objects.requireNonNull(assunto);
        Objects.requireNonNull(status);
        Objects.requireNonNull(movimentacoes);

        return new Processo(protocolo, assunto, status, movimentacoes);
    }

    public Processo(Protocolo protocolo, String assunto) {
        if (protocolo == null) {
            throw new IllegalArgumentException("Protocolo não pode ser nulo");
        }
        if (assunto == null || assunto.isBlank()) {
            throw new IllegalArgumentException("Assunto não pode ser nulo ou vazio");
        }
        this.protocolo = protocolo;
        this.assunto = assunto;
        this.status = new Aberto();
        this.movimentacoes = new ArrayList<>();
    }

    public void encaminhar(String setorDestino, String analista, String despacho) {
        String origem = switch (this.status) {
            case Aberto() -> "ABERTURA";
            case EmAnalise(String setorAtual, String responsavel) when !setorAtual.equals(setorDestino) -> setorAtual;
            case EmAnalise(String setorAtual, String responsavel) ->
                throw new IllegalStateException("Processo já está em análise no setor " + setorAtual);
            case Deferido(var parecer, var encerradoEm) -> throw new IllegalStateException("Processo já foi encerrado");
            case Indeferido(var motivo, var encerradoEm) ->
                throw new IllegalStateException("Processo já foi indeferido");
        };

        var novoStatus = new EmAnalise(setorDestino, analista);
        var mov = new Movimentacao(origem, setorDestino, despacho, Instant.now());
        this.movimentacoes.add(mov);
        this.status = novoStatus;
    }

    public void deferir(String parecer) {
        this.status = switch (this.status) {
            case Aberto() -> throw new IllegalStateException("Processo ainda não analisado");
            case EmAnalise(String setorAtual, String responsavel) -> new Deferido(parecer, Instant.now());
            case Deferido(var parecerFinal, var encerradoEm) ->
                throw new IllegalStateException("Processo já foi encerrado");
            case Indeferido(var motivo, var encerradoEm) ->
                throw new IllegalStateException("Processo já foi indeferido");
        };
    }

    public void indeferir(String motivo) {
        this.status = switch (this.status) {
            case Aberto() -> throw new IllegalStateException("Processo ainda não analisado");
            case EmAnalise(String setorAtual, String responsavel) -> new Indeferido(motivo, Instant.now());
            case Deferido(var parecerFinal, var encerradoEm) ->
                throw new IllegalStateException("Processo já foi encerrado");
            case Indeferido(var parecer, var encerradoEm) ->
                throw new IllegalStateException("Processo já foi indeferido");
        };
    }

    public String resumoStatus() {
        return switch (this.status) {
            case Aberto() -> "Em Abertura";
            case EmAnalise(String setorAtual, String responsavel) ->
                "Em análise no setor " + setorAtual + ", responsável " + responsavel;
            case Deferido(var parecer, var encerradoEm) -> "Deferido em " + encerradoEm;
            case Indeferido(var parecer, var encerradoEm) -> "Indeferido em " + encerradoEm;
        };
    }

    public Protocolo getProtocolo() {
        return this.protocolo;
    }

    public String getAssunto() {
        return this.assunto;
    }

    public StatusProcesso getStatus() {
        return this.status;
    }

    public List<Movimentacao> getMovimentacoes() {
        return List.copyOf(this.movimentacoes);
    }
}