package br.com.financeiro.conta;

import br.com.financeiro.auditoria.AuditoriaService;
import br.com.financeiro.common.BusinessException;
import br.com.financeiro.common.Money;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class TransferenciaService {
    private final TransferenciaRepository repo;
    private final ContaFinanceiraService contaService;
    private final ContaFinanceiraRepository contaRepo;
    private final AuditoriaService auditoria;

    public TransferenciaService(TransferenciaRepository repo, ContaFinanceiraService contaService, ContaFinanceiraRepository contaRepo, AuditoriaService auditoria) {
        this.repo = repo; this.contaService = contaService; this.contaRepo = contaRepo; this.auditoria = auditoria;
    }

    @Transactional
    public Transferencia transferir(String contaOrigemId, String contaDestinoId, BigDecimal valor, LocalDate data, String observacao) {
        if (contaOrigemId == null || contaDestinoId == null) throw new BusinessException("Contas de origem e destino são obrigatórias.");
        if (contaOrigemId.equals(contaDestinoId)) throw new BusinessException("Conta de origem e destino devem ser diferentes.");
        if (!Money.positive(valor)) throw new BusinessException("Valor da transferência deve ser maior que zero.");
        if (data == null) throw new BusinessException("Data da transferência é obrigatória.");
        ContaFinanceira origem = contaRepo.findById(contaOrigemId).orElseThrow(() -> new BusinessException("Conta de origem não encontrada."));
        ContaFinanceira destino = contaRepo.findById(contaDestinoId).orElseThrow(() -> new BusinessException("Conta de destino não encontrada."));
        if (!origem.isAtiva() || !destino.isAtiva()) throw new BusinessException("Contas inativas não podem ser usadas em transferências.");
        contaService.validarSaldoSuficiente(origem, Money.scale(valor));
        Transferencia t = new Transferencia();
        t.setContaOrigem(origem);
        t.setContaDestino(destino);
        t.setValor(Money.scale(valor));
        t.setDataTransferencia(data);
        t.setObservacao(observacao == null || observacao.isBlank() ? null : observacao.trim());
        t.setStatus("EFETIVADA");
        Transferencia saved = repo.save(t);
        auditoria.registrar("TRANSFERENCIA", saved.getId(), "CRIACAO", null,
                "{\"origem\":\"" + origem.getNome() + "\",\"destino\":\"" + destino.getNome() + "\",\"valor\":\"" + Money.scale(valor) + "\"}", null);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<TransferenciaResumo> listarTodas() {
        return repo.findAllComContas().stream()
                .map(t -> new TransferenciaResumo(t.getId(), t.getDataTransferencia(), t.getContaOrigem().getNome(),
                        t.getContaDestino().getNome(), t.getValor(), t.getObservacao(), t.getStatus()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TransferenciaResumo> listarPorConta(String contaId) {
        return repo.findByContaComContas(contaId).stream()
                .map(t -> new TransferenciaResumo(t.getId(), t.getDataTransferencia(), t.getContaOrigem().getNome(),
                        t.getContaDestino().getNome(), t.getValor(), t.getObservacao(), t.getStatus()))
                .toList();
    }
}
