package com.processoflow.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.processoflow.persistence.entity.ProcessoEntity;
import com.processoflow.persistence.projection.ProcessoResumoProjection;

public interface ProcessoJpaRepository extends JpaRepository<ProcessoEntity, Long> {
    Optional<ProcessoEntity> findByNumeroProtocolo(String numeroProtocolo);

    @Query("SELECT DISTINCT p FROM ProcessoEntity p LEFT JOIN FETCH p.movimentacoes LEFT JOIN FETCH p.setorAtual")
    List<ProcessoEntity> findAllComJoinFetch();

    @EntityGraph(attributePaths = { "movimentacoes", "setorAtual" })
    @Query("SELECT p FROM ProcessoEntity p")
    List<ProcessoEntity> findAllComEntityGraph();

    @Query("SELECT new com.processoflow.persistence.projection.ProcessoResumoProjection(p.numeroProtocolo, p.assunto, p.statusTipo, s.sigla, COUNT(m.id)) FROM ProcessoEntity p LEFT JOIN p.setorAtual s LEFT JOIN p.movimentacoes m GROUP BY p.id, p.numeroProtocolo, p.assunto, p.statusTipo, s.sigla")
    List<ProcessoResumoProjection> findAllResumos();

    @Query("""
            SELECT DISTINCT p FROM ProcessoEntity p
            LEFT JOIN FETCH p.setorAtual
            LEFT JOIN FETCH p.movimentacoes m
            LEFT JOIN FETCH m.setorOrigem
            LEFT JOIN FETCH m.setorDestino
            WHERE p.numeroProtocolo = :numeroProtocolo
            """)
    Optional<ProcessoEntity> findByNumeroProtocoloComDetalhes(@Param("numeroProtocolo") String numeroProtocolo);
}