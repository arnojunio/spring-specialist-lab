package com.processoflow.aop;

import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

@Aspect
public class AuditoriaAspect {
    private final AuditoriaStore store;

    public AuditoriaAspect(AuditoriaStore store) {
        Objects.requireNonNull(store);
        this.store = store;
    }

    @Around("@annotation(auditarOperacao)")
    public Object auditar(ProceedingJoinPoint pjp, AuditarOperacao auditarOperacao) throws Throwable {
        var inicio = System.nanoTime();
        var metodo = pjp.getSignature().getName();
        var operacao = auditarOperacao.value().isBlank() ? metodo : auditarOperacao.value();
        RegistroAuditoria registro;
        try {
            var resultado = pjp.proceed();
            var duracaoMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - inicio);
            registro = new RegistroAuditoria(operacao, metodo,
                    StatusAuditoria.SUCESSO, duracaoMs, "", Instant.now());
            store.registrar(registro);

            return resultado;
        } catch (Throwable e) {
            var duracaoMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - inicio);
            registro = new RegistroAuditoria(operacao, metodo,
                    StatusAuditoria.ERRO, duracaoMs, e.getMessage(), Instant.now());
            store.registrar(registro);
            throw e;
        }

    }
}
