package com.processoflow.persistence.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "movimentacao")
public class MovimentacaoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "processo_id", nullable = false)
    private ProcessoEntity processo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "setor_origem_id")
    private SetorEntity setorOrigem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "setor_destino_id", nullable = false)
    private SetorEntity setorDestino;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String despacho;

    @Column(name = "ocorrida_em", nullable = false)
    private Instant ocorridaEm;

    protected MovimentacaoEntity() {
    }

    public MovimentacaoEntity(SetorEntity setorOrigem, SetorEntity setorDestino, String despacho,
            Instant ocorridaEm) {
        this.setorOrigem = setorOrigem;
        this.setorDestino = setorDestino;
        this.despacho = despacho;
        this.ocorridaEm = ocorridaEm;
    }

    protected void setProcesso(ProcessoEntity processo) {
        this.processo = processo;
    }

    public Long getId() {
        return id;
    }

    public ProcessoEntity getProcesso() {
        return processo;
    }

    public SetorEntity getSetorOrigem() {
        return setorOrigem;
    }

    public SetorEntity getSetorDestino() {
        return setorDestino;
    }

    public String getDespacho() {
        return despacho;
    }

    public Instant getOcorridaEm() {
        return ocorridaEm;
    }

    public void setSetorOrigem(SetorEntity setorOrigem) {
        this.setorOrigem = setorOrigem;
    }

    public void setSetorDestino(SetorEntity setorDestino) {
        this.setorDestino = setorDestino;
    }

    public void setDespacho(String despacho) {
        this.despacho = despacho;
    }

    public void setOcorridaEm(Instant ocorridaEm) {
        this.ocorridaEm = ocorridaEm;
    }
}