# ADR-003: Uso de Lock Otimista (`@Version`) na entidade Processo

* **Status:** Aceito
* **Data:** 2026-12-22
* **Release:** v3.0

## Contexto
No **ProcessoFlow**, dois analistas podem abrir o mesmo processo ao mesmo tempo e tentar registrar um despacho ou alterar o status simultaneamente. Sem controle de concorrência, ocorreria o problema de *lost update* (a segunda gravação sobrescreveria silenciosamente a primeira), gerando inconsistência no histórico de tramitação.

## Decisão
Adotar **Lock Otimista** via anotação `@Version` (campo `Long version`) na entidade JPA `ProcessoEntity`. A coluna será gerenciada via migration do **Flyway** (`V2__add_version_to_processo.sql` — `ALTER TABLE processo ADD COLUMN version BIGINT NOT NULL DEFAULT 0`).

Em caso de conflito (`OptimisticLockException` / `ObjectOptimisticLockingFailureException`), o `@RestControllerAdvice` converterá o erro para HTTP `409 Conflict` no formato **RFC 7807 (`ProblemDetail`)**, instruindo o cliente a recarregar o processo antes de reenviar o despacho.

## Alternativas Consideradas
* **Lock Pessimista (`SELECT ... FOR UPDATE`):** Descartado por manter *locks* no PostgreSQL durante transações de leitura/escrita, reduzindo a vazão e aumentando o risco de *deadlocks* em um cenário onde colisões simultâneas no mesmo processo são relativamente raras.
* **Sem controle de concorrência (última escrita vence):** Descartado por violar a integridade do fluxo de tramitação.

## Consequências
* **Positivas:** Não bloqueia conexões nem linhas no banco durante leituras; implementação nativa no Hibernate com baixo overhead; detecta conflitos de forma explícita.
* **Negativas / Trade-offs:** Exige que o frontend/cliente trate o status `409 Conflict` (recarregando o estado atualizado) e que o serviço de integração/testes simule concorrência real com **Testcontainers** para validar o comportamento.
