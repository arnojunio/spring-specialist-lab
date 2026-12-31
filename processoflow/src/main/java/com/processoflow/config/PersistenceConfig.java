package com.processoflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.processoflow.persistence.adapter.JpaProcessoRepositoryAdapter;
import com.processoflow.persistence.repository.ProcessoJpaRepository;
import com.processoflow.persistence.repository.SetorJpaRepository;
import com.processoflow.repository.ProcessoRepository;

@Configuration
public class PersistenceConfig {

    @Bean
    @Primary
    public ProcessoRepository jpaProcessoRepository(ProcessoJpaRepository processoJpaRepository,
            SetorJpaRepository setorJpaRepository) {
        return new JpaProcessoRepositoryAdapter(processoJpaRepository, setorJpaRepository);
    }
}
