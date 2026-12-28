package com.processoflow.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.processoflow.persistence.entity.MovimentacaoEntity;

public interface MovimentacaoJpaRepository extends JpaRepository<MovimentacaoEntity, Long> {

}
