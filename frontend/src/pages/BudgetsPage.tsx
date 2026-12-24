import { useState, type FormEvent } from 'react';
import {
  Target,
  PiggyBank,
  Plus,
  Pencil,
  ArrowUpCircle,
  ArrowDownCircle,
  Loader2,
  Trash2,
} from 'lucide-react';
import { api } from '../lib/api';
import { formatCurrency, formatMonthYear, formatPercent, todayIso } from '../lib/format';
import { useAsyncData } from '../hooks/useAsyncData';
import { useToast } from '../contexts/ToastContext';
import { Modal } from '../components/ui/Modal';
import { ProgressBar } from '../components/ui/ProgressBar';
import { Badge } from '../components/ui/Badge';
import { Skeleton } from '../components/ui/Skeleton';
import { EmptyState } from '../components/ui/EmptyState';
import { ErrorBanner } from '../components/ui/ErrorBanner';
import type {
  ContaFinanceira,
  OrcamentoCategoriaItem,
  ReservaFinanceira,
  YearMonthState,
} from '../types/finance';

interface BudgetsPageProps {
  yearMonth: YearMonthState;
  contas: ContaFinanceira[];
  refreshKey: number;
  onRefreshAll: () => void;
}

export function BudgetsPage({ yearMonth, contas, refreshKey, onRefreshAll }: BudgetsPageProps) {
  const toast = useToast();
  const orcState = useAsyncData(
    () => api.orcamentos.resumo(yearMonth.ano, yearMonth.mes),
    [yearMonth.ano, yearMonth.mes, refreshKey]
  );
  const resState = useAsyncData(() => api.reservas.listar(), [refreshKey]);

  // Budget Modal state
  const [editingBudget, setEditingBudget] = useState<OrcamentoCategoriaItem | null>(null);
  const [budgetValue, setBudgetValue] = useState('');
  const [applyDefault, setApplyDefault] = useState(true);
  const [savingBudget, setSavingBudget] = useState(false);

  // Reserve create/edit modal state
  const [reserveModalOpen, setReserveModalOpen] = useState(false);
  const [editingReserve, setEditingReserve] = useState<ReservaFinanceira | null>(null);
  const [resNome, setResNome] = useState('');
  const [resDesc, setResDesc] = useState('');
  const [resObjetivo, setResObjetivo] = useState('');
  const [resSaldoInicial, setResSaldoInicial] = useState('0');
  const [savingReserve, setSavingReserve] = useState(false);

  // Deposit / Withdraw modal state
  const [moveReserve, setMoveReserve] = useState<{
    reserva: ReservaFinanceira;
    mode: 'DEPOSITO' | 'RETIRADA';
  } | null>(null);
  const [moveContaId, setMoveContaId] = useState('');
  const [moveValor, setMoveValor] = useState('');
  const [moveData, setMoveData] = useState(todayIso());
  const [moveObs, setMoveObs] = useState('');
  const [savingMove, setSavingMove] = useState(false);

  const contasAtivas = contas.filter((c) => c.ativa);

  const openBudgetModal = (item: OrcamentoCategoriaItem) => {
    setEditingBudget(item);
    setBudgetValue(item.valorLimite ? String(item.valorLimite) : '');
    setApplyDefault(true);
  };

  const handleSaveBudget = async (e: FormEvent) => {
    e.preventDefault();
    if (!editingBudget) return;
    const val = Number(budgetValue.replace(',', '.'));
    if (!Number.isFinite(val) || val <= 0) {
      toast.error('Informe um limite mensal maior que zero.');
      return;
    }
    setSavingBudget(true);
    try {
      await api.orcamentos.definir({
        categoriaId: editingBudget.categoriaId,
        ano: yearMonth.ano,
        mes: yearMonth.mes,
        valorLimite: Number(val.toFixed(2)),
        aplicarComoPadrao: applyDefault,
      });
      toast.success(`Orçamento de "${editingBudget.categoriaNome}" atualizado.`);
      setEditingBudget(null);
      onRefreshAll();
    } catch (err) {
      toast.error(err instanceof Error ? err.message : 'Erro ao salvar orçamento.');
    } finally {
      setSavingBudget(false);
    }
  };

  const handleRemoveBudgetOverride = async (item: OrcamentoCategoriaItem) => {
    if (!item.orcamentoId) return;
    try {
      await api.orcamentos.remover(item.orcamentoId);
      toast.success('Limite específico do mês removido.');
      onRefreshAll();
    } catch (err) {
      toast.error(err instanceof Error ? err.message : 'Erro ao remover orçamento.');
    }
  };

  const openNewReserve = () => {
    setEditingReserve(null);
    setResNome('');
    setResDesc('');
    setResObjetivo('');
    setResSaldoInicial('0');
    setReserveModalOpen(true);
  };

  const openEditReserve = (r: ReservaFinanceira) => {
    setEditingReserve(r);
    setResNome(r.nome);
    setResDesc(r.descricao ?? '');
    setResObjetivo(r.objetivoValor ? String(r.objetivoValor) : '');
    setResSaldoInicial(String(r.saldo));
    setReserveModalOpen(true);
  };

  const handleSaveReserve = async (e: FormEvent) => {
    e.preventDefault();
    if (!resNome.trim()) {
      toast.error('Informe o nome da meta.');
      return;
    }
    const obj = resObjetivo.trim() ? Number(resObjetivo.replace(',', '.')) : null;
    const inicial = resSaldoInicial.trim() ? Number(resSaldoInicial.replace(',', '.')) : 0;
    setSavingReserve(true);
    try {
      if (editingReserve) {
        await api.reservas.atualizar(editingReserve.id, {
          nome: resNome.trim(),
          descricao: resDesc.trim() || null,
          objetivoValor: obj,
        });
        toast.success('Meta atualizada.');
      } else {
        await api.reservas.criar({
          nome: resNome.trim(),
          descricao: resDesc.trim() || null,
          objetivoValor: obj,
          saldoInicial: Number.isFinite(inicial) ? inicial : 0,
        });
        toast.success('Meta de economia criada.');
      }
      setReserveModalOpen(false);
      onRefreshAll();
    } catch (err) {
      toast.error(err instanceof Error ? err.message : 'Erro ao salvar meta.');
    } finally {
      setSavingReserve(false);
    }
  };

  const openMoveReserve = (reserva: ReservaFinanceira, mode: 'DEPOSITO' | 'RETIRADA') => {
    setMoveReserve({ reserva, mode });
    setMoveContaId(contasAtivas[0]?.id ?? '');
    setMoveValor('');
    setMoveData(todayIso());
    setMoveObs('');
  };

  const handleMoveReserve = async (e: FormEvent) => {
    e.preventDefault();
    if (!moveReserve) return;
    const val = Number(moveValor.replace(',', '.'));
    if (!moveContaId || !Number.isFinite(val) || val <= 0) {
      toast.error('Selecione uma conta e informe um valor válido.');
      return;
    }
    setSavingMove(true);
    try {
      const payload = {
        contaId: moveContaId,
        valor: Number(val.toFixed(2)),
        data: moveData,
        observacao: moveObs.trim() || null,
      };
      if (moveReserve.mode === 'DEPOSITO') {
        await api.reservas.depositar(moveReserve.reserva.id, payload);
        toast.success('Aporte realizado na meta.');
      } else {
        await api.reservas.retirar(moveReserve.reserva.id, payload);
        toast.success('Resgate transferido para a conta.');
      }
      setMoveReserve(null);
      onRefreshAll();
    } catch (err) {
      toast.error(err instanceof Error ? err.message : 'Erro na movimentação da reserva.');
    } finally {
      setSavingMove(false);
    }
  };

  const orc = orcState.data;
  const reservasAtivas = (resState.data ?? []).filter((r) => r.ativa);

  return (
    <div className="space-y-8">
      {/* Section A: Monthly Budgets */}
      <section className="space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div className="flex items-center gap-2.5">
            <div className="flex h-8 w-8 items-center justify-center rounded-lg border border-indigo-500/25 bg-indigo-500/10 text-indigo-400">
              <Target className="h-4 w-4" />
            </div>
            <div>
              <h2 className="text-sm font-semibold text-slate-100">
                Orçamento Mensal — {formatMonthYear(yearMonth.ano, yearMonth.mes)}
              </h2>
              <p className="text-xs text-slate-400">
                Defina tetos de gasto por categoria e acompanhe o consumo em tempo real
              </p>
            </div>
          </div>
        </div>

        {orcState.error && <ErrorBanner message={orcState.error} onRetry={orcState.reload} />}

        {/* Consolidated Budget Summary */}
        {orcState.loading || !orc ? (
          <Skeleton className="h-28 w-full rounded-xl" />
        ) : (
          <div className="rounded-xl border border-[#1E293B] bg-[#121824] p-5">
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
              <div>
                <div className="text-xs text-slate-400">Total Orçado no Mês</div>
                <div className="tabular-nums mt-1 text-xl font-bold text-slate-100">
                  {formatCurrency(orc.totalOrcado)}
                </div>
              </div>
              <div>
                <div className="text-xs text-slate-400">Gasto nas Categorias Orçadas</div>
                <div className="tabular-nums mt-1 text-xl font-bold text-red-400">
                  {formatCurrency(orc.totalGastoComOrcamento)}
                </div>
              </div>
              <div>
                <div className="text-xs text-slate-400">Disponível do Orçamento</div>
                <div
                  className={`tabular-nums mt-1 text-xl font-bold ${
                    orc.totalRestante >= 0 ? 'text-emerald-400' : 'text-red-400'
                  }`}
                >
                  {formatCurrency(orc.totalRestante)}
                </div>
              </div>
            </div>
            <div className="mt-4 space-y-1.5">
              <div className="flex items-center justify-between text-xs text-slate-400">
                <span>Consumo geral do orçamento</span>
                <span className="tabular-nums font-medium text-slate-200">
                  {formatPercent(orc.percentualGeral)}
                </span>
              </div>
              <ProgressBar
                percent={orc.percentualGeral}
                height="md"
                tone={
                  orc.percentualGeral > 100
                    ? 'red'
                    : orc.percentualGeral >= 80
                      ? 'amber'
                      : 'emerald'
                }
              />
            </div>
          </div>
        )}

        {/* Per-Category Budget Grid */}
        {orcState.loading || !orc ? (
          <div className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-3">
            <Skeleton className="h-36 rounded-xl" />
            <Skeleton className="h-36 rounded-xl" />
            <Skeleton className="h-36 rounded-xl" />
          </div>
        ) : (
          <div className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-3">
            {orc.categorias.map((item) => {
              const barTone =
                item.status === 'EXCEDIDO'
                  ? 'red'
                  : item.status === 'ATENCAO'
                    ? 'amber'
                    : item.status === 'OK'
                      ? 'emerald'
                      : 'custom';
              return (
                <div
                  key={item.categoriaId}
                  className="flex flex-col justify-between rounded-xl border border-[#1E293B] bg-[#121824] p-4 transition-colors hover:border-slate-700/80"
                >
                  <div>
                    <div className="flex items-start justify-between gap-2">
                      <div className="flex min-w-0 items-center gap-2.5">
                        <span
                          className="h-3 w-3 shrink-0 rounded-full"
                          style={{ backgroundColor: item.categoriaCor }}
                        />
                        <div className="min-w-0">
                          <h3 className="truncate text-sm font-semibold text-slate-100">
                            {item.categoriaNome}
                          </h3>
                          <p className="text-[11px] text-slate-500">
                            {item.quantidadeTransacoes} lançamento(s) no mês
                          </p>
                        </div>
                      </div>
                      <div className="flex items-center gap-1">
                        {item.orcamentoId && (
                          <button
                            type="button"
                            onClick={() => handleRemoveBudgetOverride(item)}
                            title="Remover limite específico deste mês"
                            className="rounded-lg p-1.5 text-slate-500 hover:bg-[#1E293B] hover:text-red-400"
                          >
                            <Trash2 className="h-3.5 w-3.5" />
                          </button>
                        )}
                        <button
                          type="button"
                          onClick={() => openBudgetModal(item)}
                          title="Definir ou editar limite"
                          className="rounded-lg p-1.5 text-slate-400 hover:bg-[#1E293B] hover:text-slate-100"
                        >
                          <Pencil className="h-3.5 w-3.5" />
                        </button>
                      </div>
                    </div>

                    <div className="mt-4 flex items-baseline justify-between gap-2">
                      <span className="tabular-nums text-base font-bold text-slate-100">
                        {formatCurrency(item.valorGasto)}
                      </span>
                      {item.valorLimite ? (
                        <span className="tabular-nums text-xs text-slate-400">
                          de {formatCurrency(item.valorLimite)}
                        </span>
                      ) : (
                        <button
                          type="button"
                          onClick={() => openBudgetModal(item)}
                          className="text-xs font-medium text-indigo-400 hover:text-indigo-300"
                        >
                          + Definir limite
                        </button>
                      )}
                    </div>
                  </div>

                  <div className="mt-3 space-y-1.5">
                    <ProgressBar
                      percent={item.valorLimite ? item.percentualConsumido : 0}
                      tone={barTone}
                      customColor={item.categoriaCor}
                    />
                    <div className="flex items-center justify-between text-[11px]">
                      {item.valorLimite ? (
                        <>
                          <Badge
                            tone={
                              item.status === 'EXCEDIDO'
                                ? 'red'
                                : item.status === 'ATENCAO'
                                  ? 'amber'
                                  : 'emerald'
                            }
                          >
                            {item.status === 'EXCEDIDO'
                              ? 'Excedido'
                              : item.status === 'ATENCAO'
                                ? 'Atenção'
                                : 'Dentro do limite'}
                          </Badge>
                          <span className="tabular-nums text-slate-400">
                            {item.valorRestante !== null && item.valorRestante >= 0
                              ? `Restam ${formatCurrency(item.valorRestante)}`
                              : `Excedeu ${formatCurrency(Math.abs(item.valorRestante ?? 0))}`}
                          </span>
                        </>
                      ) : (
                        <span className="text-slate-500">Sem meta mensal configurada</span>
                      )}
                    </div>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </section>

      {/* Section B: Savings Goals (Reservas) */}
      <section className="space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-2.5">
            <div className="flex h-8 w-8 items-center justify-center rounded-lg border border-violet-500/25 bg-violet-500/10 text-violet-400">
              <PiggyBank className="h-4 w-4" />
            </div>
            <div>
              <h2 className="text-sm font-semibold text-slate-100">Metas de Economia &amp; Reservas</h2>
              <p className="text-xs text-slate-400">
                Separe valores das suas contas para objetivos específicos e reserva de emergência
              </p>
            </div>
          </div>
          <button
            type="button"
            onClick={openNewReserve}
            className="inline-flex items-center gap-1.5 rounded-xl bg-violet-600 px-3.5 py-2 text-xs font-semibold text-white transition-colors hover:bg-violet-500"
          >
            <Plus className="h-4 w-4" />
            Nova Meta
          </button>
        </div>

        {resState.loading ? (
          <div className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-3">
            <Skeleton className="h-40 rounded-xl" />
            <Skeleton className="h-40 rounded-xl" />
          </div>
        ) : reservasAtivas.length === 0 ? (
          <EmptyState
            icon={<PiggyBank className="h-5 w-5" />}
            title="Nenhuma meta de economia criada"
            description="Crie caixinhas para Reserva de Emergência, Viagens ou Investimentos e faça aportes diretos das suas contas."
            action={
              <button
                type="button"
                onClick={openNewReserve}
                className="rounded-xl bg-violet-600 px-4 py-2 text-xs font-semibold text-white hover:bg-violet-500"
              >
                Criar Primeira Meta
              </button>
            }
          />
        ) : (
          <div className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-3">
            {reservasAtivas.map((r) => (
              <div
                key={r.id}
                className="flex flex-col justify-between rounded-xl border border-[#1E293B] bg-[#121824] p-5"
              >
                <div>
                  <div className="flex items-start justify-between gap-2">
                    <div>
                      <h3 className="text-sm font-semibold text-slate-100">{r.nome}</h3>
                      {r.descricao && <p className="mt-0.5 text-xs text-slate-400">{r.descricao}</p>}
                    </div>
                    <button
                      type="button"
                      onClick={() => openEditReserve(r)}
                      className="rounded-lg p-1.5 text-slate-400 hover:bg-[#1E293B] hover:text-slate-100"
                      title="Editar meta"
                    >
                      <Pencil className="h-3.5 w-3.5" />
                    </button>
                  </div>

                  <div className="mt-4 flex items-baseline justify-between">
                    <span className="tabular-nums text-xl font-bold text-violet-300">
                      {formatCurrency(r.saldo)}
                    </span>
                    {r.objetivoValor && (
                      <span className="tabular-nums text-xs text-slate-400">
                        Meta: {formatCurrency(r.objetivoValor)}
                      </span>
                    )}
                  </div>

                  <div className="mt-3 space-y-1">
                    <ProgressBar percent={r.percentualAtingido} tone="violet" height="md" />
                    <div className="text-right text-[11px] font-medium text-slate-400">
                      {r.objetivoValor ? `${formatPercent(r.percentualAtingido)} concluído` : 'Sem alvo fixo'}
                    </div>
                  </div>
                </div>

                <div className="mt-4 grid grid-cols-2 gap-2 border-t border-[#1E293B] pt-3.5">
                  <button
                    type="button"
                    onClick={() => openMoveReserve(r, 'DEPOSITO')}
                    className="inline-flex items-center justify-center gap-1.5 rounded-lg border border-emerald-500/25 bg-emerald-500/10 py-2 text-xs font-medium text-emerald-300 transition-colors hover:bg-emerald-500/20"
                  >
                    <ArrowUpCircle className="h-3.5 w-3.5" />
                    Aportar
                  </button>
                  <button
                    type="button"
                    onClick={() => openMoveReserve(r, 'RETIRADA')}
                    className="inline-flex items-center justify-center gap-1.5 rounded-lg border border-[#1E293B] bg-[#0B0F19] py-2 text-xs font-medium text-slate-300 transition-colors hover:border-slate-700 hover:text-white"
                  >
                    <ArrowDownCircle className="h-3.5 w-3.5" />
                    Resgatar
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </section>

      {/* Budget Limit Modal */}
      <Modal
        open={Boolean(editingBudget)}
        onClose={() => setEditingBudget(null)}
        title={`Limite Mensal — ${editingBudget?.categoriaNome ?? ''}`}
        subtitle={`Competência: ${formatMonthYear(yearMonth.ano, yearMonth.mes)}`}
        size="sm"
      >
        <form onSubmit={handleSaveBudget} className="space-y-4">
          <div>
            <label className="mb-1.5 block text-xs font-medium text-slate-400">Valor Limite (R$)</label>
            <input
              type="number"
              step="0.01"
              min="0.01"
              required
              autoFocus
              value={budgetValue}
              onChange={(e) => setBudgetValue(e.target.value)}
              placeholder="Ex: 800,00"
              className="tabular-nums w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-base font-semibold text-slate-100 focus:border-indigo-500 focus:outline-none"
            />
          </div>

          <label className="flex cursor-pointer items-center gap-2.5 rounded-xl border border-[#1E293B] bg-[#0B0F19]/60 px-3.5 py-3 text-xs text-slate-300">
            <input
              type="checkbox"
              checked={applyDefault}
              onChange={(e) => setApplyDefault(e.target.checked)}
              className="h-4 w-4 rounded border-slate-700 bg-[#0B0F19] accent-indigo-600"
            />
            Aplicar também como limite padrão para os próximos meses
          </label>

          <div className="flex justify-end gap-2.5 border-t border-[#1E293B] pt-4">
            <button
              type="button"
              onClick={() => setEditingBudget(null)}
              className="rounded-xl border border-[#1E293B] bg-[#0B0F19] px-4 py-2 text-xs font-medium text-slate-300"
            >
              Cancelar
            </button>
            <button
              type="submit"
              disabled={savingBudget}
              className="inline-flex items-center gap-2 rounded-xl bg-indigo-600 px-5 py-2 text-xs font-semibold text-white hover:bg-indigo-500 disabled:opacity-60"
            >
              {savingBudget && <Loader2 className="h-3.5 w-3.5 animate-spin" />}
              Salvar Limite
            </button>
          </div>
        </form>
      </Modal>

      {/* Reserve Create/Edit Modal */}
      <Modal
        open={reserveModalOpen}
        onClose={() => setReserveModalOpen(false)}
        title={editingReserve ? 'Editar Meta de Economia' : 'Nova Meta de Economia'}
        size="sm"
      >
        <form onSubmit={handleSaveReserve} className="space-y-4">
          <div>
            <label className="mb-1.5 block text-xs font-medium text-slate-400">Nome da Meta</label>
            <input
              type="text"
              required
              value={resNome}
              onChange={(e) => setResNome(e.target.value)}
              placeholder="Ex: Reserva de Emergência"
              className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
            />
          </div>
          <div>
            <label className="mb-1.5 block text-xs font-medium text-slate-400">Descrição (opcional)</label>
            <input
              type="text"
              value={resDesc}
              onChange={(e) => setResDesc(e.target.value)}
              placeholder="Ex: 6 meses de custo de vida"
              className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
            />
          </div>
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="mb-1.5 block text-xs font-medium text-slate-400">Objetivo (R$)</label>
              <input
                type="number"
                step="0.01"
                min="0"
                value={resObjetivo}
                onChange={(e) => setResObjetivo(e.target.value)}
                placeholder="10000,00"
                className="tabular-nums w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
              />
            </div>
            {!editingReserve && (
              <div>
                <label className="mb-1.5 block text-xs font-medium text-slate-400">Saldo Inicial (R$)</label>
                <input
                  type="number"
                  step="0.01"
                  min="0"
                  value={resSaldoInicial}
                  onChange={(e) => setResSaldoInicial(e.target.value)}
                  className="tabular-nums w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
                />
              </div>
            )}
          </div>
          <div className="flex justify-end gap-2.5 border-t border-[#1E293B] pt-4">
            <button
              type="button"
              onClick={() => setReserveModalOpen(false)}
              className="rounded-xl border border-[#1E293B] bg-[#0B0F19] px-4 py-2 text-xs font-medium text-slate-300"
            >
              Cancelar
            </button>
            <button
              type="submit"
              disabled={savingReserve}
              className="inline-flex items-center gap-2 rounded-xl bg-violet-600 px-5 py-2 text-xs font-semibold text-white hover:bg-violet-500 disabled:opacity-60"
            >
              {savingReserve && <Loader2 className="h-3.5 w-3.5 animate-spin" />}
              Salvar
            </button>
          </div>
        </form>
      </Modal>

      {/* Deposit/Withdraw Modal */}
      <Modal
        open={Boolean(moveReserve)}
        onClose={() => setMoveReserve(null)}
        title={
          moveReserve?.mode === 'DEPOSITO'
            ? `Aportar em "${moveReserve.reserva.nome}"`
            : `Resgatar de "${moveReserve?.reserva.nome ?? ''}"`
        }
        subtitle={`Saldo atual da reserva: ${formatCurrency(moveReserve?.reserva.saldo ?? 0)}`}
        size="sm"
      >
        {contasAtivas.length === 0 ? (
          <p className="text-sm text-slate-400">Cadastre uma conta ativa primeiro para movimentar reservas.</p>
        ) : (
          <form onSubmit={handleMoveReserve} className="space-y-4">
            <div>
              <label className="mb-1.5 block text-xs font-medium text-slate-400">
                {moveReserve?.mode === 'DEPOSITO' ? 'Debitar da Conta' : 'Creditar na Conta'}
              </label>
              <select
                value={moveContaId}
                onChange={(e) => setMoveContaId(e.target.value)}
                className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
              >
                {contasAtivas.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.nome} ({formatCurrency(c.saldoAtual)})
                  </option>
                ))}
              </select>
            </div>
            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="mb-1.5 block text-xs font-medium text-slate-400">Valor (R$)</label>
                <input
                  type="number"
                  step="0.01"
                  min="0.01"
                  required
                  value={moveValor}
                  onChange={(e) => setMoveValor(e.target.value)}
                  className="tabular-nums w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm font-semibold text-slate-100 focus:border-indigo-500 focus:outline-none"
                />
              </div>
              <div>
                <label className="mb-1.5 block text-xs font-medium text-slate-400">Data</label>
                <input
                  type="date"
                  required
                  value={moveData}
                  onChange={(e) => setMoveData(e.target.value)}
                  className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
                />
              </div>
            </div>
            <div>
              <label className="mb-1.5 block text-xs font-medium text-slate-400">Observação</label>
              <input
                type="text"
                value={moveObs}
                onChange={(e) => setMoveObs(e.target.value)}
                placeholder="Opcional"
                className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
              />
            </div>
            <div className="flex justify-end gap-2.5 border-t border-[#1E293B] pt-4">
              <button
                type="button"
                onClick={() => setMoveReserve(null)}
                className="rounded-xl border border-[#1E293B] bg-[#0B0F19] px-4 py-2 text-xs font-medium text-slate-300"
              >
                Cancelar
              </button>
              <button
                type="submit"
                disabled={savingMove}
                className="inline-flex items-center gap-2 rounded-xl bg-indigo-600 px-5 py-2 text-xs font-semibold text-white hover:bg-indigo-500 disabled:opacity-60"
              >
                {savingMove && <Loader2 className="h-3.5 w-3.5 animate-spin" />}
                Confirmar
              </button>
            </div>
          </form>
        )}
      </Modal>
    </div>
  );
}
