# Trilha Especialista Spring — ProcessoFlow

## Fase 1 (v1.0): Spring Core & AOP
- [x] Aplicar recursos de Java 21 (Records, Sealed Classes, Pattern Matching) no domínio
- [x] Subir módulo apenas com `spring-context` e `spring-aop` (sem Spring Boot) — registrar serviços e repositórios em memória via `@Configuration` e `@Bean`
- [x] Criar Aspecto customizado (`@Around` + `@AuditarOperacao`) para medir tempo e auditar status
- [x] Reproduzir e corrigir falha de `self-invocation` em proxy AOP (comparar JDK Dynamic Proxy vs. CGLIB)

## Fase 2 (v2.0): Spring Boot & APIs
- [x] Migrar para Spring Boot Web com DTOs em Records e validação via `@Valid`
- [x] Implementar `@RestControllerAdvice` retornando erros no padrão RFC 7807 (`ProblemDetail`)
- [ ] Criar Starter próprio (`correlation-id-spring-boot-starter`) com `AutoConfiguration.imports` propagando `X-Correlation-Id` via MDC usando `@ConditionalOnProperty`
- [ ] Configurar SpringDoc (OpenAPI 3) e escrever testes `@WebMvcTest` com `MockMvc`

## Fase 3 (v3.0): Persistência & Transações
- [ ] Modelar `Processo`, `Movimentacao`, `Setor` e `DocumentoAnexo` com migrations Flyway
- [ ] Reproduzir o problema N+1 no SQL gerado e resolver com `JOIN FETCH` / `@EntityGraph` / DTO
- [ ] Adicionar `@Version` (Lock Otimista) para evitar sobrescrita em despachos simultâneos
- [ ] Aplicar `@Transactional(REQUIRES_NEW)` para persistir log de falha mesmo com rollback
- [ ] Escrever testes de integração com Testcontainers usando PostgreSQL real

## Fase 4 (v4.0): Spring Security & OAuth2
- [ ] Subir Keycloak no Docker Compose com Realm, Client e roles (`SOLICITANTE`, `ANALISTA`, `GESTOR`)
- [ ] Configurar OAuth2 Resource Server com conversor JWT -> `GrantedAuthority`
- [ ] Implementar `@PreAuthorize` + bean de segurança customizado para bloquear IDOR entre setores
- [ ] Revisar hardening: CORS, headers de segurança e proteção contra CSRF quando aplicável

## Fase 5 (v5.0): Mensageria, Hexagonal & OTel
- [ ] Refatorar núcleo de negócio para Arquitetura Hexagonal (domínio sem imports de Spring/JPA)
- [ ] Implementar Transactional Outbox + RabbitMQ com publicação via job agendado (ShedLock)
- [ ] Configurar consumidor AMQP com idempotência, retry (backoff) e Dead-Letter Queue (DLQ)
- [ ] Criar job Spring Batch em chunks para relatório de processos parados
- [ ] Instrumentar Actuator + Micrometer + OpenTelemetry (OTLP) enviando traces ao Grafana

## Fase 6 (v6.0): Cloud-Native & Governança
- [ ] Organizar domínios com Spring Modulith e validar fronteiras com `ApplicationModules.verify()`
- [ ] Adicionar testes ArchUnit garantindo isolamento do domínio e uso de DTOs nos controllers
- [ ] Proteger integração externa instável com Resilience4j (Circuit Breaker, Timeout, Retry)
- [ ] Criar Dockerfile com Layered JARs, graceful shutdown e probes do Actuator no Kind (K8s)
