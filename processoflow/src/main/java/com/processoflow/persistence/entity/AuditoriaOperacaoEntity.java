package com.processoflow.persistence.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "auditoria_operacao")
public class AuditoriaOperacaoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "operacao", nullable = false, length = 80)
    private String operacao;

    @Column(name = "numero_protocolo", nullable = false, length = 50)
    private String numeroProtocolo;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "detalhe_erro", columnDefinition = "TEXT")
    private String detalheErro;

    @Column(name = "ocorrido_em", nullable = false)
    private Instant ocorridoEm;

    protected AuditoriaOperacaoEntity() {
    }

    public AuditoriaOperacaoEntity(String operacao, String numeroProtocolo, String status, String detalheErro,
            Instant ocorridoEm) {
        this.operacao = operacao;
        this.numeroProtocolo = numeroProtocolo;
        this.status = status;
        this.detalheErro = detalheErro;
        this.ocorridoEm = ocorridoEm;
    }

    public Long getId() {
        return id;
    }

    public String getOperacao() {
        return operacao;
    }

    public String getNumeroProtocolo() {
        return numeroProtocolo;
    }

    public String getStatus() {
        return status;
    }

    public String getDetalheErro() {
        return detalheErro;
    }

    public Instant getOcorridoEm() {
        return ocorridoEm;
    }

    public void setOperacao(String operacao) {
        this.operacao = operacao;
    }

    public void setNumeroProtocolo(String numeroProtocolo) {
        this.numeroProtocolo = numeroProtocolo;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setDetalheErro(String detalheErro) {
        this.detalheErro = detalheErro;
    }

    public void setOcorridoEm(Instant ocorridoEm) {
        this.ocorridoEm = ocorridoEm;
    }
}