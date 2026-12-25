package com.processoflow.aop;

import java.time.Instant;

public record RegistroAuditoria(String operacao, String metodo, StatusAuditoria status, long duracaoMs,
                String detalheErro,
                Instant ocorridoEm) {
}
