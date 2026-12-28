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
@Table(name = "documento_anexo")
public class DocumentoAnexoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "processo_id", nullable = false)
    private ProcessoEntity processo;

    @Column(name = "nome_arquivo", length = 255, nullable = false)
    private String nomeArquivo;

    @Column(name = "content_type", length = 100, nullable = false)
    private String contentType;

    @Column(name = "tamanho_bytes", nullable = false)
    private Long tamanhoBytes;

    @Column(name = "storage_key", length = 255, nullable = false)
    private String storageKey;

    @Column(name = "anexado_em", nullable = false)
    private Instant anexadoEm;

    protected DocumentoAnexoEntity() {
    }

    public DocumentoAnexoEntity(String nomeArquivo, String contentType, Long tamanhoBytes, String storageKey,
            Instant anexadoEm) {
        this.nomeArquivo = nomeArquivo;
        this.contentType = contentType;
        this.tamanhoBytes = tamanhoBytes;
        this.storageKey = storageKey;
        this.anexadoEm = anexadoEm;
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

    public String getNomeArquivo() {
        return nomeArquivo;
    }

    public String getContentType() {
        return contentType;
    }

    public Long getTamanhoBytes() {
        return tamanhoBytes;
    }

    public String getStorageKey() {
        return storageKey;
    }

    public Instant getAnexadoEm() {
        return anexadoEm;
    }

    public void setNomeArquivo(String nomeArquivo) {
        this.nomeArquivo = nomeArquivo;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public void setTamanhoBytes(Long tamanhoBytes) {
        this.tamanhoBytes = tamanhoBytes;
    }

    public void setStorageKey(String storageKey) {
        this.storageKey = storageKey;
    }

    public void setAnexadoEm(Instant anexadoEm) {
        this.anexadoEm = anexadoEm;
    }
}
