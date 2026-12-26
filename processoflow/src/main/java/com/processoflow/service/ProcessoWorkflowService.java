package com.processoflow.service;

import java.util.Objects;

public class ProcessoWorkflowService {
    private final ProcessoService processoService;

    public ProcessoWorkflowService(ProcessoService processoService) {
        Objects.requireNonNull(processoService);
        this.processoService = processoService;
    }

    public void iniciarWorkflow(String numProtocolo, String assunto, String setorDestino, String analista,
            String despacho) {
        this.processoService.abrir(numProtocolo, assunto);
        this.processoService.encaminhar(numProtocolo, setorDestino, analista, despacho);
    }
}
