package com.processoflow.aop;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

public class AuditoriaStore {
    private final List<RegistroAuditoria> registros;

    public AuditoriaStore() {
        this.registros = new CopyOnWriteArrayList<>();
    }

    public void registrar(RegistroAuditoria registro) {
        Objects.requireNonNull(registro, "Registro de auditoria não pode ser nulo");
        this.registros.add(registro);
    }

    public List<RegistroAuditoria> listarTodos() {
        return List.copyOf(this.registros);
    }
}
