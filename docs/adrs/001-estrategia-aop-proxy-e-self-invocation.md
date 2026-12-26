# ADR-001: Estratégia de Proxy AOP (CGLIB), Isolamento de Domínio e Resolução de Self-Invocation

* **Status:** Aceito
* **Data:** 2026-12-26
* **Release:** v1.0

## Contexto
No **ProcessoFlow**, operações críticas de tramitação (`abrir`, `encaminhar`, `deferir`, `indeferir`) precisam registrar tempo de execução e status (sucesso/erro) sem poluir o núcleo de negócio com código transversal de auditoria nem acoplar `domain/`, `repository/` e `service/` ao Spring Framework. Além disso, chamadas internas (`this.metodo()`) dentro de um mesmo bean Spring ignoram silenciosamente proxies AOP (*self-invocation*), correndo o risco de perder registros de auditoria em fluxos compostos.

## Decisão
1. **Registro explícito via `@Configuration` + `@Bean`** em `AppConfig`, mantendo `domain/`, `repository/` e `service/` livres de anotações e imports do Spring.
2. **Auditoria transversal com Spring AOP (`@Around` + `@AuditarOperacao`)** usando `@EnableAspectJAutoProxy(proxyTargetClass = true)` (**CGLIB**), alinhando o comportamento desde a `v1.0` com o padrão adotado pelo Spring Boot (Fase 2) e evitando falhas de lookup caso algum bean não exponha interface.
3. **Resolução de `self-invocation` por extração de bean colaborador (`ProcessoWorkflowService`)**, que recebe o proxy de `ProcessoService` via construtor e invoca cada operação anotada externamente, garantindo a interceptação pelo `AuditoriaAspect`.

## Alternativas Consideradas
* **JDK Dynamic Proxy (`proxyTargetClass = false`):** Validado em `AopProxyComparisonTest`, porém descartado como padrão por exigir interfaces para todo bean proxied e falhar com `NoSuchBeanDefinitionException` em lookups pela classe concreta (`ProcessoServiceImpl`).
* **`AopContext.currentProxy()` com `exposeProxy = true`:** Descartado por acoplar diretamente a camada de serviço à API do Spring AOP e falhar quando a classe é executada fora do container.
* **Self-injection (`@Lazy` injetando o próprio `ProcessoService`):** Descartado por introduzir dependência circular (bloqueada por padrão no Spring Boot moderno).
* **AspectJ Compile-Time / Load-Time Weaving:** Descartado por adicionar complexidade de build/agente JVM desnecessária para a escala atual do projeto.

## Consequências
* **Positivas:** Domínio e serviços permanecem 100% desacoplados do Spring (preparando a Arquitetura Hexagonal da `v5.0`); auditoria funciona de forma uniforme sem duplicação; fluxos compostos ficam com responsabilidades mais claras (SRP); comportamento já alinhado ao default CGLIB do Spring Boot.
* **Negativas / Trade-offs:** Proxies CGLIB não conseguem interceptar métodos ou classes `final` (nem `private`), e desenvolvedores do time precisam respeitar a regra de não chamar métodos anotados via `this.` dentro do mesmo bean (preferindo sempre extrair um colaborador).
