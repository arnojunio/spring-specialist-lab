package com.processoflow.aop;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

import com.processoflow.repository.InMemoryProcessoRepository;
import com.processoflow.repository.ProcessoRepository;
import com.processoflow.service.ProcessoService;
import com.processoflow.service.ProcessoServiceImpl;
import com.processoflow.service.ProcessoWorkflowService;

public class AopProxyComparisonTest {

    static class BaseBeanConfig {
        @Bean
        public ProcessoService processoService(ProcessoRepository processoRepository) {
            return new ProcessoServiceImpl(processoRepository);
        }

        @Bean
        public ProcessoRepository processoRepository() {
            return new InMemoryProcessoRepository();
        }

        @Bean
        public AuditoriaStore auditoriaStore() {
            return new AuditoriaStore();
        }

        @Bean
        public AuditoriaAspect auditoriaAspect(AuditoriaStore auditoriaStore) {
            return new AuditoriaAspect(auditoriaStore);
        }

        @Bean
        public ProcessoWorkflowService processoWorkflowService(ProcessoService processoService) {
            return new ProcessoWorkflowService(processoService);
        }
    }

    @Configuration
    @EnableAspectJAutoProxy(proxyTargetClass = false)
    static class JdkProxyConfig extends BaseBeanConfig {
    }

    @Configuration
    @EnableAspectJAutoProxy(proxyTargetClass = true)
    static class CglibProxyConfig extends BaseBeanConfig {
    }

    @Test
    void deveUsarJdkDynamicProxyENaoPermitirLookupPelaClasseConcreta() {
        try (var ctx = new AnnotationConfigApplicationContext(JdkProxyConfig.class)) {
            var service = ctx.getBean(ProcessoService.class);
            assertTrue(AopUtils.isJdkDynamicProxy(service));
            assertFalse(AopUtils.isCglibProxy(service));
            assertThrows(NoSuchBeanDefinitionException.class, () -> ctx.getBean(ProcessoServiceImpl.class));
        }
    }

    @Test
    void deveUsarCglibProxyEPermitirLookupPelaClasseConcreta() {
        try (var ctx = new AnnotationConfigApplicationContext(CglibProxyConfig.class)) {
            var service = ctx.getBean(ProcessoService.class);
            assertTrue(AopUtils.isCglibProxy(service));
            assertFalse(AopUtils.isJdkDynamicProxy(service));
            assertDoesNotThrow(() -> ctx.getBean(ProcessoServiceImpl.class));
        }
    }

    @ParameterizedTest
    @ValueSource(classes = { JdkProxyConfig.class, CglibProxyConfig.class })
    void deveFalharAuditoriaPorSelfInvocationEmAmbosOsProxies(Class<?> configClass) {
        try (var ctx = new AnnotationConfigApplicationContext(configClass)) {
            var processoService = ctx.getBean(ProcessoService.class);
            processoService.abrirEEncaminharComSelfInvocation("123", "Assunto 1", "DTI", "Arno Morais",
                    "despacho de teste");

            var auditoriaStore = ctx.getBean(AuditoriaStore.class);
            assertEquals(0, auditoriaStore.listarTodos().size(), "Nenhum registro de auditoria deveria existir");
        }
    }

    @ParameterizedTest
    @ValueSource(classes = { JdkProxyConfig.class, CglibProxyConfig.class })
    void deveAuditarCorretamenteViaWorkflowServiceEmAmbosOsProxies(Class<?> configClass) {
        try (var ctx = new AnnotationConfigApplicationContext(configClass)) {
            var processoWorkflowService = ctx.getBean(ProcessoWorkflowService.class);
            processoWorkflowService.iniciarWorkflow("123", "Assunto 1", "DTI", "Arno Morais",
                    "despacho de teste");

            var auditoriaStore = ctx.getBean(AuditoriaStore.class);
            assertEquals(2, auditoriaStore.listarTodos().size());
        }
    }

}
