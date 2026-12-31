# ADR-004: Arquitetura de Persistência JPA, Flyway, Mitigação de N+1 e Transações `REQUIRES_NEW`

* **Status:** Aceito
* **Data:** 2026-12-31
* **Release:** v3.0

## Contexto
Ao introduzir persistência relacional com PostgreSQL 16 no **ProcessoFlow**, precisávamos evitar os quatro antipadrões mais comuns em aplicações Spring Data JPA em produção: (1) acoplar o domínio rico em Java 21 a anotações `@Entity` e proxies do Hibernate, (2) evoluir o schema de forma implícita via `ddl-auto: update`, (3) degradar performance silenciosamente com *Open Session in View* (OSIV) e consultas N+1, e (4) perder registros de auditoria de falhas quando uma transação sofre rollback.

## Decisão
1. **Schema versionado com Flyway + `ddl-auto: validate` + `open-in-view: false`:** Toda alteração de schema ocorre via migrations SQL imutáveis (`V1` a `V3`) com índices explícitos em FKs e `TIMESTAMPTZ` mapeado para `Instant`. O Hibernate apenas valida o schema no startup, e a sessão JPA é encerrada ao sair da fronteira transacional (sem queries ocultas durante serialização JSON).
2. **Isolamento do domínio via Adapter JPA (`JpaProcessoRepositoryAdapter` + `@Primary`):** As entidades JPA (`*Entity`) e repositórios Spring Data ficam isolados em `com.processoflow.persistence`. O `JpaProcessoRepositoryAdapter` implementa a porta `ProcessoRepository` traduzindo entidades para o domínio via `Processo.reconstituir(...)`, sendo ativado no contexto Spring Boot via `@Primary` em `PersistenceConfig` — preservando zero imports de Spring/JPA no domínio e mantendo os testes de Spring Core puro da Fase 1 com `InMemoryProcessoRepository`.
3. **Estratégia explícita contra N+1:** Todos os relacionamentos `@ManyToOne` usam `FetchType.LAZY` (sobrescrevendo o default `EAGER` da JPA). Leituras com associações usam `JOIN FETCH` (`findByNumeroProtocoloComDetalhes` / `findAllComJoinFetch`), `@EntityGraph` (`findAllComEntityGraph`) ou Projeção em DTO `record` (`ProcessoResumoProjection`), verificadas por asserção de contagem de queries com `Hibernate Statistics`.
4. **Auditoria resiliente a rollback com `@Transactional(REQUIRES_NEW)`:** A gravação da auditoria (`AuditoriaPersistenciaService`) reside em bean separado do fluxo de negócio (`TramitacaoTransacionalService`) para evitar *self-invocation* e garantir commit independente da tabela `auditoria_operacao` mesmo quando a transação externa sofre rollback.
5. **Testes de integração com PostgreSQL 16 real (Testcontainers):** Suítes `@DataJpaTest` e `@SpringBootTest(RANDOM_PORT)` executam contra PostgreSQL real em containers efêmeros (`@ServiceConnection`), validando migrations Flyway, constraints, locks e fluxo HTTP ponta a ponta.

## Alternativas Consideradas
* **Anotar diretamente a classe de domínio `Processo` com `@Entity`:** Descartado por vazar detalhes de infraestrutura (construtor sem argumentos, setters/mutabilidade, `StatusProcesso` selado difícil de mapear diretamente) para o núcleo de negócio, contrariando a evolução planejada para Arquitetura Hexagonal (Fase 5).
* **Usar H2 em memória nos testes de integração:** Descartado por mascarar diferenças de dialeto SQL, índices, `TIMESTAMPTZ` e comportamento de locks/transações do PostgreSQL.
* **Manter `open-in-view: true` (padrão do Spring Boot):** Descartado por segurar conexões do HikariCP durante toda a renderização HTTP e ocultar consultas N+1 na camada Web.

## Consequências
* **Positivas:** Domínio 100% agnóstico de JPA/Spring já na Fase 3; schema auditável e reproduzível entre ambientes; zero N+1 nas consultas de leitura e fluxo E2E validado em banco real; histórico de falhas preservado mesmo sob rollback.
* **Negativas / Trade-offs:** Maior volume de código de mapeamento entre `*Entity` e domínio no adapter; `@Transactional(REQUIRES_NEW)` consome 2 conexões simultâneas do pool HikariCP por requisição ativa (exigindo dimensionamento cuidadoso do pool e risco de *pool starvation* sob alta concorrência); testes de integração dependem de Docker disponível no ambiente/CI.
