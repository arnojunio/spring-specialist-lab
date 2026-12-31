package com.processoflow.persistence.adapter;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

import com.processoflow.domain.Aberto;
import com.processoflow.domain.Deferido;
import com.processoflow.domain.EmAnalise;
import com.processoflow.domain.Indeferido;
import com.processoflow.domain.Movimentacao;
import com.processoflow.domain.Processo;
import com.processoflow.domain.Protocolo;
import com.processoflow.domain.StatusProcesso;
import com.processoflow.persistence.entity.MovimentacaoEntity;
import com.processoflow.persistence.entity.ProcessoEntity;
import com.processoflow.persistence.entity.SetorEntity;
import com.processoflow.persistence.repository.ProcessoJpaRepository;
import com.processoflow.persistence.repository.SetorJpaRepository;
import com.processoflow.repository.ProcessoRepository;

public class JpaProcessoRepositoryAdapter implements ProcessoRepository {

    private final ProcessoJpaRepository processoJpaRepository;

    private final SetorJpaRepository setorJpaRepository;

    public JpaProcessoRepositoryAdapter(ProcessoJpaRepository processoJpaRepository,
            SetorJpaRepository setorJpaRepository) {
        this.processoJpaRepository = processoJpaRepository;
        this.setorJpaRepository = setorJpaRepository;
    }

    @Override
    @Transactional
    public void salvar(Processo processo) {
        ProcessoEntity processoEntity = this.processoJpaRepository
                .findByNumeroProtocoloComDetalhes(processo.getProtocolo().numero())
                .orElseGet(() -> new ProcessoEntity(
                        processo.getProtocolo().numero(),
                        processo.getAssunto(),
                        null,
                        null,
                        "ABERTO",
                        Instant.now()));

        processoEntity.setNumeroProtocolo(processo.getProtocolo().numero());
        processoEntity.setAssunto(processo.getAssunto());
        String statusTipo;
        SetorEntity setorAtual = null;
        String analistaAtual = null;
        String parecerOuMotivo = null;
        Instant encerradoEm = null;
        switch (processo.getStatus()) {
            case Aberto() -> {
                statusTipo = "ABERTO";
                setorAtual = null;
                analistaAtual = null;
                parecerOuMotivo = null;
                encerradoEm = null;
            }
            case EmAnalise(String setor, String analista) -> {
                statusTipo = "EM_ANALISE";
                setorAtual = buscarOuCriarSetor(setor);
                analistaAtual = analista;
            }
            case Deferido(String parecer, Instant dataEncerramento) -> {
                statusTipo = "DEFERIDO";
                parecerOuMotivo = parecer;
                encerradoEm = dataEncerramento;
            }
            case Indeferido(String motivo, Instant dataEncerramento) -> {
                statusTipo = "INDEFERIDO";
                parecerOuMotivo = motivo;
                encerradoEm = dataEncerramento;
            }
        }
        processoEntity.setStatusTipo(statusTipo);
        processoEntity.setSetorAtual(setorAtual);
        processoEntity.setAnalistaAtual(analistaAtual);
        processoEntity.setParecerOuMotivo(parecerOuMotivo);
        processoEntity.setEncerradoEm(encerradoEm);

        var movsDominio = processo.getMovimentacoes();
        for (int i = processoEntity.getMovimentacoes().size(); i < movsDominio.size(); i++) {
            var mov = movsDominio.get(i);
            SetorEntity origem = "ABERTURA".equals(mov.origem()) ? null : buscarOuCriarSetor(mov.origem());
            SetorEntity destino = buscarOuCriarSetor(mov.destino());
            processoEntity
                    .adicionarMovimentacao(new MovimentacaoEntity(origem, destino, mov.despacho(), mov.ocorridaEm()));
        }

        this.processoJpaRepository.save(processoEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Processo> buscarPorProtocolo(Protocolo protocolo) {
        Optional<ProcessoEntity> processo = this.processoJpaRepository.findByNumeroProtocoloComDetalhes(
                protocolo.numero());
        return processo.map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Processo> buscarTodos() {
        var processos = this.processoJpaRepository.findAllComJoinFetch();
        return processos.stream()
                .map(this::toDomain)
                .toList();
    }

    private SetorEntity buscarOuCriarSetor(String sigla) {
        return this.setorJpaRepository.findBySigla(sigla)
                .orElseGet(() -> {
                    return this.setorJpaRepository.save(new SetorEntity(sigla, sigla));
                });
    }

    private Processo toDomain(ProcessoEntity entity) {
        StatusProcesso status = switch (entity.getStatusTipo()) {
            case "ABERTO" -> new Aberto();
            case "EM_ANALISE" -> new EmAnalise(entity.getSetorAtual().getSigla(), entity.getAnalistaAtual());
            case "DEFERIDO" -> new Deferido(entity.getParecerOuMotivo(), entity.getEncerradoEm());
            case "INDEFERIDO" -> new Indeferido(entity.getParecerOuMotivo(), entity.getEncerradoEm());
            default -> throw new IllegalStateException("Status desconhecido: " + entity.getStatusTipo());
        };
        List<Movimentacao> movimentacoes = entity.getMovimentacoes().stream()
                .map(m -> new Movimentacao(m.getSetorOrigem() == null ? "ABERTURA" : m.getSetorOrigem().getSigla(),
                        m.getSetorDestino().getSigla(), m.getDespacho(), m.getOcorridaEm()))
                .toList();

        return Processo.reconstituir(new Protocolo(entity.getNumeroProtocolo()), entity.getAssunto(), status,
                movimentacoes);
    }
}
