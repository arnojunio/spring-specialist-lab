package com.processoflow.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.processoflow.persistence.entity.AuditoriaOperacaoEntity;

public interface AuditoriaOperacaoJpaRepository extends JpaRepository<AuditoriaOperacaoEntity, Long> {
    List<AuditoriaOperacaoEntity> findByNumeroProtocolo(String numeroProtocolo);
}
