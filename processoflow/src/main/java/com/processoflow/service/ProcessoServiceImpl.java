package com.processoflow.service;

import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

import com.processoflow.aop.AuditarOperacao;
import com.processoflow.domain.Processo;
import com.processoflow.domain.Protocolo;
import com.processoflow.repository.ProcessoRepository;

public class ProcessoServiceImpl implements ProcessoService {
    private final ProcessoRepository processoRepository;

    public ProcessoServiceImpl(ProcessoRepository processoRepository) {
        Objects.requireNonNull(processoRepository, "ProcessoRepository não pode ser nulo");
        this.processoRepository = processoRepository;
    }

    @Override
    @AuditarOperacao("ABRIR_PROCESSO")
    public void abrir(String numProtocolo, String assunto) {
        Protocolo protocolo = new Protocolo(numProtocolo);
        if (this.processoRepository.buscarPorProtocolo(protocolo).isPresent()) {
            throw new IllegalArgumentException("Processo já existe com o protocolo: " + numProtocolo);
        }
        Processo processo = new Processo(protocolo, assunto);
        this.processoRepository.salvar(processo);
    }

    @Override
    @AuditarOperacao("ENCAMINHAR_PROCESSO")
    public void encaminhar(String numProtocolo, String setorDestino, String analista, String despacho) {
        Processo processo = this.buscarProcessoOuRetornarErro(numProtocolo);
        processo.encaminhar(setorDestino, analista, despacho);
        this.processoRepository.salvar(processo);
    }

    @Override
    @AuditarOperacao("DEFERIR_PROCESSO")
    public void deferir(String numProtocolo, String parecer) {
        Processo processo = this.buscarProcessoOuRetornarErro(numProtocolo);
        processo.deferir(parecer);
        this.processoRepository.salvar(processo);
    }

    @Override
    @AuditarOperacao("INDEFERIR_PROCESSO")
    public void indeferir(String numProtocolo, String motivo) {
        Processo processo = this.buscarProcessoOuRetornarErro(numProtocolo);
        processo.indeferir(motivo);
        this.processoRepository.salvar(processo);
    }

    @Override
    public Optional<Processo> buscarPorProtocolo(Protocolo protocolo) {
        return this.processoRepository.buscarPorProtocolo(protocolo);
    }

    private Processo buscarProcessoOuRetornarErro(String numProtocolo) {
        return this.processoRepository.buscarPorProtocolo(new Protocolo(numProtocolo))
                .orElseThrow(
                        () -> new NoSuchElementException("Processo não encontrado para o protocolo: " + numProtocolo));
    }

    @Override
    public void abrirEEncaminharComSelfInvocation(
            String numProtocolo, String assunto, String setorDestino, String analista, String despacho) {

        this.abrir(numProtocolo, assunto);
        this.encaminhar(numProtocolo, setorDestino, analista, despacho);
    }

}