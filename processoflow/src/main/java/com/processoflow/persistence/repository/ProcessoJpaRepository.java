package com.processoflow.persistence.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.processoflow.persistence.entity.ProcessoEntity;

public interface ProcessoJpaRepository extends JpaRepository<ProcessoEntity, Long> {
    Optional<ProcessoEntity> findByNumeroProtocolo(String numeroProtocolo);
}
