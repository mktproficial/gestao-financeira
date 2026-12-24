package br.com.financeiro.movimentacao;

import br.com.financeiro.common.StatusMovimentacao;
import br.com.financeiro.common.TipoMovimentacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface MovimentacaoRepository extends JpaRepository<Movimentacao, String> {
    @Query("select distinct m from Movimentacao m left join fetch m.pessoa left join fetch m.conta left join fetch m.categoria left join fetch m.subcategoria left join fetch m.grupo where m.pessoa.id = :pessoaId order by m.dataCompetencia desc, m.createdAt desc")
    List<Movimentacao> findDetalhadaByPessoaId(String pessoaId);

    @Query("select distinct m from Movimentacao m left join fetch m.pessoa left join fetch m.conta left join fetch m.categoria left join fetch m.subcategoria left join fetch m.grupo where m.grupo.id = :grupoId order by m.dataCompetencia desc, m.createdAt desc")
    List<Movimentacao> findDetalhadaByGrupoId(String grupoId);

    @Query("select distinct m from Movimentacao m left join fetch m.pessoa left join fetch m.conta left join fetch m.categoria left join fetch m.subcategoria left join fetch m.grupo where m.conta.id = :contaId order by m.dataCompetencia desc, m.createdAt desc")
    List<Movimentacao> findDetalhadaByContaId(String contaId);

    @Query("select distinct m from Movimentacao m left join fetch m.pessoa left join fetch m.conta left join fetch m.categoria left join fetch m.subcategoria left join fetch m.grupo order by m.dataCompetencia desc, m.createdAt desc")
    List<Movimentacao> findAllDetalhada();

    @Query("select m from Movimentacao m left join fetch m.pessoa left join fetch m.conta left join fetch m.categoria left join fetch m.subcategoria left join fetch m.grupo where m.id = :id")
    java.util.Optional<Movimentacao> findDetalhadaById(String id);

    List<Movimentacao> findByPessoaIdOrderByDataCompetenciaDesc(String pessoaId);
    List<Movimentacao> findByGrupoIdOrderByDataCompetenciaDesc(String grupoId);
    List<Movimentacao> findByContaIdOrderByDataCompetenciaDesc(String contaId);
    List<Movimentacao> findAllByOrderByDataCompetenciaDesc();

    @Query("select coalesce(sum(m.valor),0) from Movimentacao m where m.conta.id = :contaId and m.tipo = :tipo and m.status = :status")
    BigDecimal somaPorContaETipo(String contaId, TipoMovimentacao tipo, StatusMovimentacao status);

    @Query("select coalesce(sum(m.valor),0) from Movimentacao m where m.conta.id = :contaId and m.tipo = :tipo and m.status = :status and m.dataCaixa between :inicio and :fim")
    BigDecimal somaPorContaTipoPeriodoCaixa(String contaId, TipoMovimentacao tipo, StatusMovimentacao status, LocalDate inicio, LocalDate fim);

    @Query("select coalesce(sum(m.valor),0) from Movimentacao m where m.tipo = :tipo and m.status = :status and m.dataCompetencia between :inicio and :fim")
    BigDecimal somaPorTipoPeriodoCompetencia(TipoMovimentacao tipo, StatusMovimentacao status, LocalDate inicio, LocalDate fim);

    @Query("select coalesce(sum(m.valor),0) from Movimentacao m where m.tipo = :tipo and m.status = :status and m.dataCaixa between :inicio and :fim")
    BigDecimal somaPorTipoPeriodoCaixa(TipoMovimentacao tipo, StatusMovimentacao status, LocalDate inicio, LocalDate fim);

    @Query("select coalesce(sum(m.valor),0) from Movimentacao m where m.pessoa.id = :pessoaId and m.tipo = :tipo and m.status = :status and m.dataCompetencia between :inicio and :fim")
    BigDecimal somaPorPessoaTipoPeriodoCompetencia(String pessoaId, TipoMovimentacao tipo, StatusMovimentacao status, LocalDate inicio, LocalDate fim);

    @Query("select coalesce(sum(m.valor),0) from Movimentacao m where m.pessoa.id = :pessoaId and m.tipo = :tipo and m.status = :status and m.dataCaixa between :inicio and :fim")
    BigDecimal somaPorPessoaTipoPeriodoCaixa(String pessoaId, TipoMovimentacao tipo, StatusMovimentacao status, LocalDate inicio, LocalDate fim);

    @Query("select coalesce(sum(m.valor),0) from Movimentacao m where m.grupo.id = :grupoId and m.tipo = :tipo and m.status = :status and m.dataCompetencia between :inicio and :fim")
    BigDecimal somaPorGrupoTipoPeriodoCompetencia(String grupoId, TipoMovimentacao tipo, StatusMovimentacao status, LocalDate inicio, LocalDate fim);

    @Query("select m.categoria.id, coalesce(sum(m.valor),0), count(m.id) from Movimentacao m " +
            "where m.tipo = :tipo and m.status = :status and m.categoria is not null " +
            "and m.dataCompetencia between :inicio and :fim group by m.categoria.id")
    List<Object[]> somaGastosPorCategoriaCompetencia(TipoMovimentacao tipo, StatusMovimentacao status, LocalDate inicio, LocalDate fim);

    @Query("select distinct m from Movimentacao m left join fetch m.pessoa left join fetch m.conta left join fetch m.categoria left join fetch m.subcategoria left join fetch m.grupo " +
            "where (:pessoaId is null or m.pessoa.id = :pessoaId) and (:grupoId is null or m.grupo.id = :grupoId) and (:tipo is null or m.tipo = :tipo) " +
            "and m.dataCompetencia between :inicio and :fim order by m.dataCompetencia desc, m.createdAt desc")
    List<Movimentacao> filtrarDetalhado(String pessoaId, String grupoId, TipoMovimentacao tipo, LocalDate inicio, LocalDate fim);

    @Query("select distinct m from Movimentacao m left join fetch m.pessoa left join fetch m.conta left join fetch m.categoria left join fetch m.subcategoria left join fetch m.grupo " +
            "where (:pessoaId is null or m.pessoa.id = :pessoaId) " +
            "and (:grupoId is null or m.grupo.id = :grupoId) " +
            "and (:tipo is null or m.tipo = :tipo) " +
            "and (:categoriaId is null or m.categoria.id = :categoriaId or m.subcategoria.id = :categoriaId) " +
            "and (:contaId is null or m.conta.id = :contaId) " +
            "and (:status is null or m.status = :status) " +
            "and (:busca is null or lower(m.descricao) like lower(concat('%', :busca, '%')) or lower(coalesce(m.observacoes, '')) like lower(concat('%', :busca, '%'))) " +
            "and m.dataCompetencia between :inicio and :fim " +
            "order by m.dataCompetencia desc, m.createdAt desc")
    List<Movimentacao> filtrarAvancado(String pessoaId, String grupoId, TipoMovimentacao tipo,
                                       String categoriaId, String contaId, StatusMovimentacao status,
                                       String busca, LocalDate inicio, LocalDate fim);

    @Query("select m from Movimentacao m where (:pessoaId is null or m.pessoa.id = :pessoaId) and (:grupoId is null or m.grupo.id = :grupoId) and (:tipo is null or m.tipo = :tipo) and m.dataCompetencia between :inicio and :fim order by m.dataCompetencia desc")
    List<Movimentacao> filtrar(String pessoaId, String grupoId, TipoMovimentacao tipo, LocalDate inicio, LocalDate fim);

    @Query(value = "select coalesce(sum(valor),0) from pagamentos_fatura where conta_id = :contaId", nativeQuery = true)
    BigDecimal somaPagamentosFaturaPorConta(String contaId);

    @Query(value = "select coalesce(sum(case when d.natureza = 'PAGAR' then pd.valor_total when d.natureza = 'RECEBER' then -pd.valor_total else 0 end),0) " +
            "from pagamentos_divida pd join dividas d on d.id = pd.divida_id where pd.conta_id = :contaId", nativeQuery = true)
    BigDecimal somaPagamentosDividaPorConta(String contaId);
}
