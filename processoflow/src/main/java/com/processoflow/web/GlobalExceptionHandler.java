package com.processoflow.web;

import java.net.URI;
import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.processoflow.exceptions.ProcessoNotFoundException;
import com.processoflow.exceptions.ProtocoloDuplicadoException;
import com.processoflow.web.dtos.InvalidField;

import jakarta.persistence.OptimisticLockException;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ProcessoNotFoundException.class)
    public ProblemDetail handleNotFound(ProcessoNotFoundException e) {
        return this.buildProblem(HttpStatus.NOT_FOUND, "not-found", "Processo não encontrado", e.getMessage());
    }

    @ExceptionHandler(ProtocoloDuplicadoException.class)
    public ProblemDetail handleDuplicatedProtocol(ProtocoloDuplicadoException e) {
        return this.buildProblem(HttpStatus.CONFLICT, "duplicated-protocol", "Protocolo duplicado", e.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail handleIllegalState(IllegalStateException e) {
        return this.buildProblem(HttpStatus.UNPROCESSABLE_ENTITY, "illegal-state", "Estado inválido",
                e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(IllegalArgumentException e) {
        return this.buildProblem(HttpStatus.BAD_REQUEST, "invalid-argument", "Argumento inválido", e.getMessage());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        var problem = buildProblem(HttpStatus.BAD_REQUEST, "validation-error", "Dados inválidos",
                "Um ou mais campos estão inválidos");

        var errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new InvalidField(error.getField(), error.getDefaultMessage()))
                .toList();

        problem.setProperty("errors", errors);

        return ResponseEntity.status(status).headers(headers).body(problem);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleInternalServerError(Exception e) {
        log.error("Erro interno: {}", e.getMessage(), e);
        return this.buildProblem(HttpStatus.INTERNAL_SERVER_ERROR, "internal-error", "Erro interno",
                "Ocorreu um erro inesperado. Tente novamente mais tarde.");
    }

    @ExceptionHandler({ OptimisticLockException.class, ObjectOptimisticLockingFailureException.class })
    public ProblemDetail handleOptimisticLock(RuntimeException e) {
        return this.buildProblem(HttpStatus.CONFLICT, "optimistic-lock-conflict", "Conflito de concorrência",
                "O registro foi atualizado por outro usuário. Tente novamente.");
    }

    private ProblemDetail buildProblem(HttpStatus status, String typeSlug, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setType(URI.create("https://processoflow.com/errors/" + typeSlug));
        problem.setProperty("timestamp", Instant.now());

        return problem;
    }
}