package com.processoflow.exceptions;

public class ProcessoNotFoundException extends RuntimeException {
    public ProcessoNotFoundException(String message) {
        super(message);
    }
}
