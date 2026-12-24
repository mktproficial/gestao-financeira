package br.com.financeiro.orcamento;

import br.com.financeiro.api.dto.output.OrcamentoCategoriaItemResponse;
import br.com.financeiro.api.dto.output.OrcamentoMensalResumoResponse;
import br.com.financeiro.auditoria.AuditoriaService;
import br.com.financeiro.categoria.Categoria;
import br.com.financeiro.categoria.CategoriaRepository;
import br.com.financeiro.common.BusinessException;
import br.com.financeiro.common.Money;
import br.com.financeiro.common.StatusMovimentacao;
import br.com.financeiro.common.TipoCategoria;
import br.com.financeiro.common.TipoMovimentacao;
import br.com.financeiro.movimentacao.MovimentacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

@Service
public class OrcamentoService {
    private final OrcamentoCategoriaRepository repo;
    private final CategoriaRepository categoriaRepo;
    private final MovimentacaoRepository movRepo;
    private final AuditoriaService auditoria;

    public OrcamentoService(OrcamentoCategoriaRepository repo,
                            CategoriaRepository categoriaRepo,
                            MovimentacaoRepository movRepo,
                            AuditoriaService auditoria) {
        this.repo = repo;
        this.categoriaRepo = categoriaRepo;
        this.movRepo = movRepo;
        this.auditoria = auditoria;
    }

    @Transactional(readOnly = true)
    public OrcamentoMensalResumoResponse resumoMensal(int ano, int mes) {
        YearMonth ym = YearMonth.of(ano, mes);
        LocalDate inicio = ym.atDay(1);
        LocalDate fim = ym.atEndOfMonth();

        List<Categoria> categoriasDespesa = categoriaRepo.findByTipoAndParentIsNullAndAtivaTrueOrderByNomeAsc(TipoCategoria.DESPESA);
        Map<String, OrcamentoCategoria> especificos = new HashMap<>();
        for (OrcamentoCategoria o : repo.findByCompetenciaComCategoria(ano, mes)) {
            especificos.put(o.getCategoria().getId(), o);
        }

        Map<String, BigDecimal> gastosMap = new HashMap<>();
        Map<String, Long> qtdMap = new HashMap<>();
        for (Object[] row : movRepo.somaGastosPorCategoriaCompetencia(TipoMovimentacao.DESPESA, StatusMovimentacao.EFETIVADA, inicio, fim)) {
            String catId = (String) row[0];
            if (catId != null) {
                BigDecimal val = row[1] instanceof BigDecimal bd ? bd : new BigDecimal(row[1].toString());
                long count = row[2] instanceof Number n ? n.longValue() : 0L;
                gastosMap.put(catId, Money.scale(val));
                qtdMap.put(catId, count);
            }
        }

        List<OrcamentoCategoriaItemResponse> itens = new ArrayList<>();
        BigDecimal totalOrcado = BigDecimal.ZERO;
        BigDecimal totalGasto = BigDecimal.ZERO;
        BigDecimal totalGastoComOrcamento = BigDecimal.ZERO;

        for (Categoria c : categoriasDespesa) {
            OrcamentoCategoria esp = especificos.get(c.getId());
            BigDecimal limiteEsp = esp != null ? Money.scale(esp.getValorLimite()) : null;
            BigDecimal limitePadrao = c.getLimiteMensal() != null ? Money.scale(c.getLimiteMensal()) : null;
            BigDecimal limiteEfetivo = limiteEsp != null ? limiteEsp : limitePadrao;
            BigDecimal gasto = gastosMap.getOrDefault(c.getId(), BigDecimal.ZERO);
            long qtd = qtdMap.getOrDefault(c.getId(), 0L);

            totalGasto = totalGasto.add(gasto);

            BigDecimal restante = null;
            double perc = 0.0;
            String status = "SEM_LIMITE";
            if (limiteEfetivo != null && limiteEfetivo.compareTo(BigDecimal.ZERO) > 0) {
                totalOrcado = totalOrcado.add(limiteEfetivo);
                totalGastoComOrcamento = totalGastoComOrcamento.add(gasto);
                restante = Money.scale(limiteEfetivo.subtract(gasto));
                perc = gasto.multiply(BigDecimal.valueOf(100))
                        .divide(limiteEfetivo, 1, RoundingMode.HALF_UP)
                        .doubleValue();
                if (perc > 100.0) {
                    status = "EXCEDIDO";
                } else if (perc >= 80.0) {
                    status = "ATENCAO";
                } else {
                    status = "OK";
                }
            }

            itens.add(new OrcamentoCategoriaItemResponse(
                    esp != null ? esp.getId() : null,
                    c.getId(),
                    c.getNome(),
                    c.getCor() != null ? c.getCor() : "#6366F1",
                    limiteEfetivo,
                    limiteEsp,
                    limitePadrao,
                    Money.scale(gasto),
                    restante,
                    perc,
                    qtd,
                    status
            ));
        }

        // Ordena: primeiro com orçamento (maior % primeiro), depois gastos sem limite (maior gasto), depois alfabético
        itens.sort((a, b) -> {
            boolean aHas = a.valorLimite() != null;
            boolean bHas = b.valorLimite() != null;
            if (aHas != bHas) return aHas ? -1 : 1;
            if (aHas) {
                int cmp = Double.compare(b.percentualConsumido(), a.percentualConsumido());
                if (cmp != 0) return cmp;
            }
            int cmpGasto = b.valorGasto().compareTo(a.valorGasto());
            if (cmpGasto != 0) return cmpGasto;
            return a.categoriaNome().compareToIgnoreCase(b.categoriaNome());
        });

        BigDecimal totalRestante = Money.scale(totalOrcado.subtract(totalGastoComOrcamento));
        double percGeral = totalOrcado.compareTo(BigDecimal.ZERO) > 0
                ? totalGastoComOrcamento.multiply(BigDecimal.valueOf(100))
                .divide(totalOrcado, 1, RoundingMode.HALF_UP)
                .doubleValue()
                : 0.0;

        return new OrcamentoMensalResumoResponse(
                ano, mes,
                Money.scale(totalOrcado),
                Money.scale(totalGasto),
                Money.scale(totalGastoComOrcamento),
                totalRestante,
                percGeral,
                itens
        );
    }

    @Transactional
    public OrcamentoCategoriaItemResponse definir(String categoriaId, int ano, int mes, BigDecimal valorLimite, boolean aplicarComoPadrao) {
        if (!Money.positive(valorLimite)) {
            throw new BusinessException("Valor limite do orçamento deve ser maior que zero.");
        }
        Categoria cat = categoriaRepo.findById(categoriaId)
                .orElseThrow(() -> new BusinessException("Categoria não encontrada."));
        if (cat.getTipo() != TipoCategoria.DESPESA) {
            throw new BusinessException("Orçamentos só podem ser definidos para categorias de despesa.");
        }
        BigDecimal valor = Money.scale(valorLimite);

        OrcamentoCategoria orc = repo.findByCategoriaIdAndCompetencia(categoriaId, ano, mes)
                .orElseGet(() -> {
                    OrcamentoCategoria novo = new OrcamentoCategoria();
                    novo.setCategoria(cat);
                    novo.setCompetenciaAno(ano);
                    novo.setCompetenciaMes(mes);
                    return novo;
                });
        orc.setValorLimite(valor);
        OrcamentoCategoria saved = repo.save(orc);

        if (aplicarComoPadrao) {
            cat.setLimiteMensal(valor);
            categoriaRepo.save(cat);
        }

        auditoria.registrar("ORCAMENTO", saved.getId(), "ALTERACAO", null,
                "{\"categoriaId\":\"" + categoriaId + "\",\"ano\":" + ano + ",\"mes\":" + mes + ",\"limite\":\"" + valor + "\"}", null);

        return resumoMensal(ano, mes).categorias().stream()
                .filter(i -> i.categoriaId().equals(categoriaId))
                .findFirst()
                .orElseThrow();
    }

    @Transactional
    public void remover(String id) {
        OrcamentoCategoria orc = repo.findById(id)
                .orElseThrow(() -> new BusinessException("Orçamento não encontrado."));
        repo.delete(orc);
        auditoria.registrar("ORCAMENTO", id, "EXCLUSAO", null, null, null);
    }
}
