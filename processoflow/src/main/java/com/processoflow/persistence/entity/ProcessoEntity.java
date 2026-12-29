package com.processoflow.persistence.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "processo")
public class ProcessoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_protocolo", nullable = false, unique = true, length = 50)
    private String numeroProtocolo;

    @Column(nullable = false, length = 100)
    private String assunto;

    @Column(nullable = false, length = 30)
    private String statusTipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "setor_atual_id")
    private SetorEntity setorAtual;

    @Column(name = "analista_atual", length = 120)
    private String analistaAtual;

    @Column(columnDefinition = "TEXT")
    private String parecerOuMotivo;

    @Column(name = "encerrado_em")
    private Instant encerradoEm;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    @OneToMany(mappedBy = "processo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MovimentacaoEntity> movimentacoes = new ArrayList<>();

    @OneToMany(mappedBy = "processo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DocumentoAnexoEntity> documentosAnexos = new ArrayList<>();

    @Version
    @Column(nullable = false)
    private Long version;

    protected ProcessoEntity() {
    }

    public ProcessoEntity(String numeroProtocolo, String assunto, SetorEntity setorAtual, String analistaAtual,
            String statusTipo, Instant criadoEm) {
        this.numeroProtocolo = numeroProtocolo;
        this.assunto = assunto;
        this.setorAtual = setorAtual;
        this.analistaAtual = analistaAtual;
        this.statusTipo = statusTipo;
        this.criadoEm = criadoEm;
    }

    public void adicionarMovimentacao(MovimentacaoEntity mov) {
        mov.setProcesso(this);
        this.movimentacoes.add(mov);
    }

    public void adicionarDocumentoAnexo(DocumentoAnexoEntity doc) {
        doc.setProcesso(this);
        this.documentosAnexos.add(doc);
    }

    public Long getId() {
        return id;
    }

    public String getNumeroProtocolo() {
        return numeroProtocolo;
    }

    public String getAssunto() {
        return assunto;
    }

    public String getStatusTipo() {
        return statusTipo;
    }

    public SetorEntity getSetorAtual() {
        return setorAtual;
    }

    public String getAnalistaAtual() {
        return analistaAtual;
    }

    public String getParecerOuMotivo() {
        return parecerOuMotivo;
    }

    public Instant getEncerradoEm() {
        return encerradoEm;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Long getVersion() {
        return version;
    }

    public List<MovimentacaoEntity> getMovimentacoes() {
        return movimentacoes;
    }

    public List<DocumentoAnexoEntity> getDocumentosAnexos() {
        return documentosAnexos;
    }

    public void setNumeroProtocolo(String numeroProtocolo) {
        this.numeroProtocolo = numeroProtocolo;
    }

    public void setAssunto(String assunto) {
        this.assunto = assunto;
    }

    public void setStatusTipo(String statusTipo) {
        this.statusTipo = statusTipo;
    }

    public void setSetorAtual(SetorEntity setorAtual) {
        this.setorAtual = setorAtual;
    }

    public void setAnalistaAtual(String analistaAtual) {
        this.analistaAtual = analistaAtual;
    }

    public void setParecerOuMotivo(String parecerOuMotivo) {
        this.parecerOuMotivo = parecerOuMotivo;
    }

    public void setEncerradoEm(Instant encerradoEm) {
        this.encerradoEm = encerradoEm;
    }

    public void setCriadoEm(Instant criadoEm) {
        this.criadoEm = criadoEm;
    }
}
