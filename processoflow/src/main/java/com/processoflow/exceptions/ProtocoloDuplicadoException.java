package com.processoflow.exceptions;

public class ProtocoloDuplicadoException extends RuntimeException {
    public ProtocoloDuplicadoException() {
        super("Já existe um protocolo com este número!");
    }

    public ProtocoloDuplicadoException(String message) {
        super(message);
    }
}
