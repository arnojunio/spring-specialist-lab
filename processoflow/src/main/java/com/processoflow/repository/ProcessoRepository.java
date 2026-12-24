package com.processoflow.repository;

import java.util.List;
import java.util.Optional;

import com.processoflow.domain.Processo;
import com.processoflow.domain.Protocolo;

public interface ProcessoRepository {
    void salvar(Processo processo);

    Optional<Processo> buscarPorProtocolo(Protocolo protocolo);

    List<Processo> buscarTodos();
}