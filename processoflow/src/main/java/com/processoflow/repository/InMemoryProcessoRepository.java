package com.processoflow.repository;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.processoflow.domain.Processo;
import com.processoflow.domain.Protocolo;

public class InMemoryProcessoRepository implements ProcessoRepository {

    private final Map<Protocolo, Processo> processos = new ConcurrentHashMap<>();

    @Override
    public void salvar(Processo processo) {
        Objects.requireNonNull(processo, "Processo não pode ser nulo");
        processos.put(processo.getProtocolo(), processo);
    }

    @Override
    public Optional<Processo> buscarPorProtocolo(Protocolo protocolo) {
        return Optional.ofNullable(processos.get(protocolo));
    }

    @Override
    public List<Processo> buscarTodos() {
        return List.copyOf(processos.values());
    }

}