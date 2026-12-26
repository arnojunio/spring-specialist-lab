package com.processoflow.exceptions;

public class ProcessoNotFoundException extends RuntimeException {
    public ProcessoNotFoundException(String protocolo) {
        super("Processo não encontrado com o protocolo: " + protocolo);
    }
}
