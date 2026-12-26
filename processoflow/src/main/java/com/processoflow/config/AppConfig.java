package com.processoflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

import com.processoflow.aop.AuditoriaAspect;
import com.processoflow.aop.AuditoriaStore;
import com.processoflow.repository.InMemoryProcessoRepository;
import com.processoflow.repository.ProcessoRepository;
import com.processoflow.service.ProcessoService;
import com.processoflow.service.ProcessoServiceImpl;
import com.processoflow.service.ProcessoWorkflowService;

@Configuration
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class AppConfig {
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