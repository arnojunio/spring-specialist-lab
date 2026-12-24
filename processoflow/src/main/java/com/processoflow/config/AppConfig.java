package com.processoflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.processoflow.repository.InMemoryProcessoRepository;
import com.processoflow.repository.ProcessoRepository;
import com.processoflow.service.ProcessoService;
import com.processoflow.service.ProcessoServiceImpl;

@Configuration
public class AppConfig {
    @Bean
    public ProcessoService processoService(ProcessoRepository processoRepository) {
        return new ProcessoServiceImpl(processoRepository);
    }

    @Bean
    public ProcessoRepository processoRepository() {
        return new InMemoryProcessoRepository();
    }
}