package com.processoflow.persistence.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.processoflow.persistence.entity.SetorEntity;

public interface SetorJpaRepository extends JpaRepository<SetorEntity, Long> {
    Optional<SetorEntity> findBySigla(String sigla);
}
