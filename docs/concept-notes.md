# Concept Notes — Armadilhas e Aprendizados

Registre aqui os principais insights, bugs e armadilhas encontrados ao longo das 6 fases do **ProcessoFlow**.

## Fase 1 (v1.0) — Spring Core & AOP
- **Records e Compact Constructors (Fail-Fast vs. Fail-Silent e Shallow Immutability):** Nunca mascarar dados inválidos com fallbacks genéricos (ex.: `"-"`) em Value Objects, pois dois objetos inválidos passam a ser iguais (`equals == true`). Valide lançando `IllegalArgumentException` antes de qualquer normalização. Além disso, `record` só garante **imutabilidade rasa** (`final` na referência): se um componente for coleção mutável (`List`, `Set`, `Map`), faça cópia defensiva no compact constructor (`List.copyOf(...)`) para evitar mutação externa e corrupção de `hashCode()` em `HashMap`/`HashSet`.
- **Sealed Interfaces + Pattern Matching (`switch`) no Java 21:** Evite `default:` ao fazer `switch` sobre uma hierarquia `sealed` para preservar a checagem de exaustividade em tempo de compilação. O `case` com guarda `when` deve sempre preceder o `case` sem guarda do mesmo tipo (regra de *dominance*). Unnamed patterns (`_`) só se tornaram finais no Java 22 (JEP 456) — em `--release 21`, nomeie as variáveis.
- **Atomicidade e imutabilidade defensiva na entidade:** Instanciar e validar novos objetos (`EmAnalise`, `Movimentacao`) *antes* de mutar `status` ou adicionar à lista evita estado inconsistente se uma validação falhar; expor coleções via `List.copyOf(...)` bloqueia mutação externa.
- **JUnit 5 + Maven e tempo não-determinístico:** Em projetos Maven sem Spring Boot, declarar `maven-surefire-plugin` (3.x) é obrigatório para que testes JUnit 5 não sejam ignorados silenciosamente. Usar `assertThrows` em vez de `try/catch`, lembrar que `Optional.empty()` não é `null` (usar `isPresent()`/`orElseThrow()`), e que `Instant.now()` acopla ao relógio do sistema (solução arquitetural: injetar `java.time.Clock`).
- **Spring Core puro (`@Configuration`, `@Bean` e `AnnotationConfigApplicationContext`):** Registrar beans explicitamente via `@Configuration` + `@Bean` mantém `domain/`, `repository/` e `service/` 100% livres de imports do Spring. Receber dependências como parâmetro no método `@Bean` funciona tanto em *Full Mode* (`proxyBeanMethods = true`) quanto em *Lite Mode* (`false`). Sem `@ComponentScan`, esquecer um `@Bean` só falha em runtime com `NoSuchBeanDefinitionException`.
- **Singletons, concorrência e isolamento em testes:** Beans Spring são `singleton` por padrão — existe uma única instância compartilhada por todas as threads, e o Spring **não** sincroniza nem isola estado entre requisições. Serviços devem ser **stateless** (campos mutáveis de requisição em um `@Service` causam *race condition* e vazamento de dados entre usuários), e repositórios em memória precisam usar `ConcurrentHashMap` (lembrando que `ConcurrentHashMap.get(null)` lança `NullPointerException`, diferente de `HashMap`). Dois `@Bean`s do mesmo tipo sem `@Primary`/`@Qualifier` compilam normalmente, mas falham em runtime com `NoUniqueBeanDefinitionException`. Sempre fechar `AnnotationConfigApplicationContext` (`try-with-resources` ou `@AfterEach`), recriando o contexto por teste para isolar estado em memória.
- **Spring AOP (`@EnableAspectJAutoProxy`, `@Aspect`, `@Around`):** Sem Spring Boot, `spring-aop` sozinho não interpreta `@Aspect`/`@Around` — é obrigatório adicionar `org.aspectj:aspectjweaver`. A anotação alvo (`@AuditarOperacao`) exige `@Retention(RetentionPolicy.RUNTIME)` para ser visível em execução, e a classe do aspecto precisa de `@Aspect` (sem ela, o bean é ignorado silenciosamente). Em `@Around`, sempre retornar o resultado de `pjp.proceed()`, capturar `Throwable` e relançar (`throw e`) para nunca engolir exceções, e medir latência com `System.nanoTime()` (monotônico) + `TimeUnit.NANOSECONDS.toMillis(...)` (validando `>= 0` em testes para evitar *flakiness*). Em testes de exceção, nunca usar `try/catch` (gera falso positivo se a exceção for engolida) — use `assertThrows` seguido das asserções no store.
- **`self-invocation` e JDK Dynamic Proxy vs. CGLIB:** Em Spring AOP (baseado em proxy em runtime), chamadas internas via `this.metodo(...)` pulam o proxy e ignoram silenciosamente qualquer advice (`@AuditarOperacao`, `@Transactional`, `@Cacheable`, `@Async`, `@PreAuthorize`). Isso ocorre **tanto** em **JDK Dynamic Proxy** (`proxyTargetClass = false`, baseado em interface, onde lookup pela classe concreta lança `NoSuchBeanDefinitionException`) quanto em **CGLIB** (`proxyTargetClass = true`, subclasse dinâmica, que permite lookup concreto mas não intercepta métodos/classes `final`). A correção arquitetural recomendada é extrair um bean colaborador (`ProcessoWorkflowService`) que chama os métodos através do proxy injetado — evitando `AopContext.currentProxy()` (acoplamento ao Spring) e *self-injection* (dependência circular). Atenção ao combinar `@Configuration`s: se qualquer `@EnableAspectJAutoProxy` declarar `proxyTargetClass = true`, o CGLIB prevalece para todo o contexto.

## Fase 2 (v2.0) — Spring Boot & APIs
-

## Fase 3 (v3.0) — Persistência & Transações
-

## Fase 4 (v4.0) — Spring Security & OAuth2
-

## Fase 5 (v5.0) — Mensageria, Hexagonal & OTel
-

## Fase 6 (v6.0) — Cloud-Native & Governança
-
