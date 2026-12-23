package com.processoflow.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class ProtocoloTest {
    @Test
    void shoudCreateANewProtocoloWithValidData() {
        Protocolo protocolo = new Protocolo("123456789");
        assertNotNull(protocolo);
    }

    @Test
    void shouldNotCreateANewProtocoloWithInvalidData() {
        var exception = assertThrows(IllegalArgumentException.class, () -> new Protocolo(""));
        assertEquals("Número do protocolo não pode ser nulo ou vazio", exception.getMessage());
    }
}
