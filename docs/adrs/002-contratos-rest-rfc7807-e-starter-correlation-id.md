# ADR-002: Contratos REST em Records, Padronização RFC 7807 (`ProblemDetail`) e Starter Próprio de `X-Correlation-Id`

* **Status:** Aceito
* **Data:** 2026-12-27
* **Release:** v2.0

## Contexto
Ao expor o **ProcessoFlow** como API HTTP com Spring Boot 3, precisávamos garantir três propriedades desde a primeira versão web: (1) desacoplar o contrato JSON das entidades de domínio (`Processo` e `StatusProcesso`), (2) devolver erros consistentes e seguros para clientes sem expor exceções internas, e (3) propagar um identificador de correlação (`X-Correlation-Id`) em logs e respostas HTTP de forma reutilizável entre futuros serviços, sem acoplar o filtro ao `@ComponentScan` da aplicação.

## Decisão
1. **Fronteira Web com DTOs em `record` + `@Valid`:** `ProcessoController` aceita e retorna exclusivamente DTOs (`*Request` / `ProcessoResponse` / `MovimentacaoResponse`), usando `switch` exaustivo sobre `StatusProcesso` para serialização, `201 Created` com header `Location` na abertura e documentação viva via SpringDoc OpenAPI 3 (`2.8.6`).
2. **Tratamento global de erros com RFC 7807 (`ProblemDetail`):** `GlobalExceptionHandler` (`@RestControllerAdvice` estendendo `ResponseEntityExceptionHandler`) combinado com `spring.mvc.problemdetails.enabled: true`, mapeando `ProcessoNotFoundException` (`404`), `ProtocoloDuplicadoException` (`409`), `IllegalStateException` (`422`), `IllegalArgumentException` / `@Valid` (`400` com lista `InvalidField`) e fallback `500` com log SLF4J sem vazar detalhes internos.
3. **Starter reutilizável (`correlation-id-spring-boot-starter`) em projeto multi-módulo Maven:** Empacotado como biblioteca JAR (sem `spring-boot-maven-plugin`) em pacote externo (`br.com.specialist.starter.correlation`), descoberto exclusivamente via `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`, condicionado por `@ConditionalOnWebApplication(SERVLET)`, `@ConditionalOnProperty(..., matchIfMissing = true)` e `@ConditionalOnMissingBean`. O `CorrelationIdFilter` (`OncePerRequestFilter`, `Ordered.HIGHEST_PRECEDENCE`) escreve o header antes de `filterChain.doFilter(...)` e limpa o SLF4J MDC obrigatoriamente em bloco `finally`.
4. **Testes em fatia Web (`@WebMvcTest` + `MockMvc` + `@MockitoBean`):** Validam o contrato HTTP, Bean Validation e RFC 7807 sem subir o container completo, enquanto o starter é validado com `WebApplicationContextRunner`.

## Alternativas Consideradas
* **Expor a entidade `Processo` diretamente no `@RestController`:** Descartado por acoplar o contrato JSON à estrutura interna do domínio, gerar risco de *mass assignment* e criar problemas futuros de serialização/N+1 com JPA (Fase 3).
* **Formato customizado de erro (classe `ApiError` proprietária):** Descartado em favor da RFC 7807 (`ProblemDetail`), que é padrão de indústria e possui suporte nativo no Spring Framework 6 / Boot 3.
* **Implementar o `CorrelationIdFilter` direto dentro do módulo `processoflow`:** Descartado por impedir reutilização entre serviços e por esconder o mecanismo real de auto-configuração do Spring Boot 3.

## Consequências
* **Positivas:** Contrato HTTP estável e auto-documentado (Swagger UI + `application/problem+json`); rastreabilidade ponta a ponta em logs via MDC sem vazamento de `ThreadLocal` no pool de threads; starter plug-and-play testado de forma isolada e desligável via propriedade; suíte Web rápida com `@WebMvcTest`.
* **Negativas / Trade-offs:** Maior quantidade de arquivos de DTO/mapeamento; estrutura multi-módulo Maven exige rodar `mvn install` (ou executar a partir do reactor na raiz) para atualizar o artefato do starter no repositório local antes de rodar `processoflow` isoladamente.
