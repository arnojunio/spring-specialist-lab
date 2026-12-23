---
name: code-review-spring
description: Checklist rigoroso de revisão de código Spring por fase (v1.0 a v6.0) do projeto ProcessoFlow.
---

# Code Review — Especialista Spring

Ao revisar código em `processoflow/`, aplique os critérios da fase ativa em `docs/roadmap-progress.md`:

- **v1.0 (Spring Core & AOP):**
  - Há chamadas internas (`self-invocation`) burlando proxies AOP?
  - Beans e escopos (`singleton`, `prototype`) estão bem definidos sem estado mutável compartilhado indevidamente?
  - Recursos de Java 21 (Records, Sealed Classes, Pattern Matching) foram bem aproveitados?
- **v2.0 (Spring Boot & APIs):**
  - DTOs são Java Records com Bean Validation (`@Valid`)?
  - Exceções globais retornam RFC 7807 (`ProblemDetail`) via `@RestControllerAdvice`?
  - O starter customizado usa `AutoConfiguration.imports` e `@ConditionalOnProperty`?
- **v3.0 (Persistência & Transações):**
  - Proibido `ddl-auto=update` (deve usar Flyway).
  - Existe risco de N+1 nas consultas de listas/relacionamentos?
  - Entidades concorrentes usam `@Version` (Lock Otimista) quando apropriado?
  - Testes de repositório usam Testcontainers com PostgreSQL real?
- **v4.0 (Spring Security & OAuth2):**
  - Endpoints sensíveis possuem `@PreAuthorize` e proteção contra IDOR (escopo por setor/usuário)?
  - Conversor JWT -> `GrantedAuthority` está limpo e testado?
- **v5.0 (Mensageria, Hexagonal & OTel):**
  - O núcleo de domínio tem zero imports de Spring ou JPA?
  - Publicação de eventos usa Transactional Outbox + ShedLock?
  - Consumidores AMQP são idempotentes e possuem retry/DLQ?
- **v6.0 (Cloud-Native & Governança):**
  - Fronteiras de módulos validadas com Spring Modulith / ArchUnit?
  - Integrações externas protegidas com Resilience4j?
  - Dockerfile usa Layered JARs e Actuator expõe probes de liveness/readiness?
