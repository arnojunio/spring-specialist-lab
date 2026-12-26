package com.processoflow.service;

import java.util.Optional;

import com.processoflow.domain.Processo;
import com.processoflow.domain.Protocolo;

public interface ProcessoService {
    void abrir(String numProtocolo, String assunto);

    void encaminhar(String numProtocolo, String setorDestino, String analista, String despacho);

    void deferir(String numProtocolo, String parecer);

    void indeferir(String numProtocolo, String motivo);

    Optional<Processo> buscarPorProtocolo(Protocolo protocolo);

    void abrirEEncaminharComSelfInvocation(String numProtocolo, String assunto, String setorDestino, String analista,
            String despacho);
}