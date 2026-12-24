import { useMemo, useState } from 'react';
import {
  Search,
  ArrowUpRight,
  ArrowDownLeft,
  CheckCircle2,
  Pencil,
  Ban,
  Download,
  Filter,
  X,
  Plus,
  Loader2,
} from 'lucide-react';
import { api } from '../lib/api';
import { currentYearMonth, formatCurrency, formatDate, monthBounds, shiftYearMonth } from '../lib/format';
import { useAsyncData } from '../hooks/useAsyncData';
import { useToast } from '../contexts/ToastContext';
import { Badge } from '../components/ui/Badge';
import { TableRowsSkeleton } from '../components/ui/Skeleton';
import { EmptyState } from '../components/ui/EmptyState';
import { ErrorBanner } from '../components/ui/ErrorBanner';
import type {
  Categoria,
  ContaFinanceira,
  Movimentacao,
  StatusMovimentacao,
  TipoMovimentacao,
} from '../types/finance';

interface TransactionsPageProps {
  contas: ContaFinanceira[];
  categorias: Categoria[];
  refreshKey: number;
  onRefreshAll: () => void;
  onOpenNewTransaction: () => void;
  onEditTransaction: (mov: Movimentacao) => void;
}

export function TransactionsPage({
  contas,
  categorias,
  refreshKey,
  onRefreshAll,
  onOpenNewTransaction,
  onEditTransaction,
}: TransactionsPageProps) {
  const toast = useToast();
  const initialBounds = monthBounds(currentYearMonth().ano, currentYearMonth().mes);

  const [busca, setBusca] = useState('');
  const [tipo, setTipo] = useState<TipoMovimentacao | ''>('');
  const [categoriaId, setCategoriaId] = useState('');
  const [contaId, setContaId] = useState('');
  const [status, setStatus] = useState<StatusMovimentacao | ''>('');
  const [inicio, setInicio] = useState(initialBounds.inicio);
  const [fim, setFim] = useState(initialBounds.fim);
  const [busyId, setBusyId] = useState<string | null>(null);
  const [exporting, setExporting] = useState<'PDF' | 'EXCEL' | null>(null);

  const movState = useAsyncData(
    () =>
      api.movimentacoes.listar({
        busca: busca.trim() || undefined,
        tipo: tipo || undefined,
        categoriaId: categoriaId || undefined,
        contaId: contaId || undefined,
        status: status || undefined,
        inicio: inicio || undefined,
        fim: fim || undefined,
      }),
    [busca, tipo, categoriaId, contaId, status, inicio, fim, refreshKey]
  );

  const items = movState.data ?? [];

  const totals = useMemo(() => {
    let entradas = 0;
    let despesas = 0;
    let pendentes = 0;
    for (const m of items) {
      if (m.status === 'CANCELADA') continue;
      if (m.status === 'PENDENTE') pendentes++;
      if (m.tipo === 'ENTRADA') entradas += m.valor;
      else despesas += m.valor;
    }
    return { entradas, despesas, saldo: entradas - despesas, pendentes };
  }, [items]);

  const applyPreset = (preset: 'this_month' | 'last_month' | 'all') => {
    const now = currentYearMonth();
    if (preset === 'this_month') {
      const b = monthBounds(now.ano, now.mes);
      setInicio(b.inicio);
      setFim(b.fim);
    } else if (preset === 'last_month') {
      const prev = shiftYearMonth(now, -1);
      const b = monthBounds(prev.ano, prev.mes);
      setInicio(b.inicio);
      setFim(b.fim);
    } else {
      setInicio('');
      setFim('');
    }
  };

  const clearFilters = () => {
    setBusca('');
    setTipo('');
    setCategoriaId('');
    setContaId('');
    setStatus('');
    applyPreset('this_month');
  };

  const handleEfetivar = async (m: Movimentacao) => {
    setBusyId(m.id);
    try {
      await api.movimentacoes.efetivar(m.id);
      toast.success('Transação marcada como efetivada.');
      onRefreshAll();
    } catch (err) {
      toast.error(err instanceof Error ? err.message : 'Erro ao efetivar transação.');
    } finally {
      setBusyId(null);
    }
  };

  const handleCancelar = async (m: Movimentacao) => {
    if (!window.confirm(`Deseja cancelar a transação "${m.descricao}"?`)) return;
    setBusyId(m.id);
    try {
      await api.movimentacoes.cancelar(m.id, 'Cancelado pelo usuário no painel');
      toast.success('Transação cancelada.');
      onRefreshAll();
    } catch (err) {
      toast.error(err instanceof Error ? err.message : 'Erro ao cancelar transação.');
    } finally {
      setBusyId(null);
    }
  };

  const handleExport = async (formato: 'PDF' | 'EXCEL') => {
    const start = inicio || '2020-01-01';
    const end = fim || '2099-12-31';
    setExporting(formato);
    try {
      const generated = await api.relatorios.gerarMovimentacoes({
        inicio: start,
        fim: end,
        porCaixa: false,
        formato,
      });
      await api.relatorios.baixarArquivo(generated.downloadUrl, generated.arquivo);
      toast.success(`Relatório ${formato} baixado.`);
    } catch (err) {
      toast.error(err instanceof Error ? err.message : 'Erro ao exportar relatório.');
    } finally {
      setExporting(null);
    }
  };

  return (
    <div className="space-y-5">
      {/* Filtered Summary Strip */}
      <section className="grid grid-cols-1 gap-3.5 sm:grid-cols-4">
        <div className="rounded-xl border border-[#1E293B] bg-[#121824] px-4 py-3.5">
          <div className="text-[11px] font-medium text-slate-400">Receitas no Filtro</div>
          <div className="tabular-nums mt-1 text-lg font-bold text-emerald-400">
            {formatCurrency(totals.entradas)}
          </div>
        </div>
        <div className="rounded-xl border border-[#1E293B] bg-[#121824] px-4 py-3.5">
          <div className="text-[11px] font-medium text-slate-400">Despesas no Filtro</div>
          <div className="tabular-nums mt-1 text-lg font-bold text-red-400">
            {formatCurrency(totals.despesas)}
          </div>
        </div>
        <div className="rounded-xl border border-[#1E293B] bg-[#121824] px-4 py-3.5">
          <div className="text-[11px] font-medium text-slate-400">Resultado do Período</div>
          <div
            className={`tabular-nums mt-1 text-lg font-bold ${
              totals.saldo >= 0 ? 'text-slate-100' : 'text-red-400'
            }`}
          >
            {totals.saldo > 0 ? '+' : ''}
            {formatCurrency(totals.saldo)}
          </div>
        </div>
        <div className="rounded-xl border border-[#1E293B] bg-[#121824] px-4 py-3.5">
          <div className="text-[11px] font-medium text-slate-400">Lançamentos</div>
          <div className="mt-1 flex items-center gap-2">
            <span className="tabular-nums text-lg font-bold text-slate-100">{items.length}</span>
            {totals.pendentes > 0 && <Badge tone="amber">{totals.pendentes} pendente(s)</Badge>}
          </div>
        </div>
      </section>

      {/* Filter Bar */}
      <section className="space-y-3 rounded-xl border border-[#1E293B] bg-[#121824] p-4">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="relative min-w-[220px] flex-1">
            <Search className="pointer-events-none absolute top-1/2 left-3.5 h-4 w-4 -translate-y-1/2 text-slate-500" />
            <input
              type="text"
              value={busca}
              onChange={(e) => setBusca(e.target.value)}
              placeholder="Buscar por descrição ou observação..."
              className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] py-2 pr-3.5 pl-10 text-xs text-slate-100 placeholder-slate-500 focus:border-indigo-500 focus:outline-none"
            />
          </div>

          <div className="flex items-center gap-1 rounded-xl border border-[#1E293B] bg-[#0B0F19] p-1">
            {([
              { id: '', label: 'Todos' },
              { id: 'ENTRADA', label: 'Receitas' },
              { id: 'DESPESA', label: 'Despesas' },
            ] as const).map((t) => (
              <button
                key={t.id}
                type="button"
                onClick={() => setTipo(t.id)}
                className={`rounded-lg px-3 py-1.5 text-xs font-medium transition-colors ${
                  tipo === t.id
                    ? 'bg-[#1E293B] text-slate-100'
                    : 'text-slate-400 hover:text-slate-200'
                }`}
              >
                {t.label}
              </button>
            ))}
          </div>

          <div className="flex items-center gap-2">
            <button
              type="button"
              disabled={exporting !== null}
              onClick={() => handleExport('PDF')}
              className="inline-flex items-center gap-1.5 rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3 py-2 text-xs font-medium text-slate-300 transition-colors hover:border-slate-700 hover:text-white disabled:opacity-50"
            >
              {exporting === 'PDF' ? (
                <Loader2 className="h-3.5 w-3.5 animate-spin" />
              ) : (
                <Download className="h-3.5 w-3.5" />
              )}
              PDF
            </button>
            <button
              type="button"
              disabled={exporting !== null}
              onClick={() => handleExport('EXCEL')}
              className="inline-flex items-center gap-1.5 rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3 py-2 text-xs font-medium text-slate-300 transition-colors hover:border-slate-700 hover:text-white disabled:opacity-50"
            >
              {exporting === 'EXCEL' ? (
                <Loader2 className="h-3.5 w-3.5 animate-spin" />
              ) : (
                <Download className="h-3.5 w-3.5" />
              )}
              Excel
            </button>
          </div>
        </div>

        <div className="grid grid-cols-1 gap-2.5 sm:grid-cols-2 lg:grid-cols-6">
          <select
            value={categoriaId}
            onChange={(e) => setCategoriaId(e.target.value)}
            className="rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3 py-2 text-xs text-slate-200 focus:border-indigo-500 focus:outline-none"
          >
            <option value="">Todas categorias</option>
            {categorias.map((c) => (
              <option key={c.id} value={c.id}>
                {c.nome} ({c.tipo === 'ENTRADA' ? 'Rec' : 'Desp'})
              </option>
            ))}
          </select>

          <select
            value={contaId}
            onChange={(e) => setContaId(e.target.value)}
            className="rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3 py-2 text-xs text-slate-200 focus:border-indigo-500 focus:outline-none"
          >
            <option value="">Todas contas</option>
            {contas.map((c) => (
              <option key={c.id} value={c.id}>
                {c.nome}
              </option>
            ))}
          </select>

          <select
            value={status}
            onChange={(e) => setStatus(e.target.value as StatusMovimentacao | '')}
            className="rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3 py-2 text-xs text-slate-200 focus:border-indigo-500 focus:outline-none"
          >
            <option value="">Todos status</option>
            <option value="EFETIVADA">Efetivadas</option>
            <option value="PENDENTE">Pendentes</option>
            <option value="CANCELADA">Canceladas</option>
          </select>

          <input
            type="date"
            value={inicio}
            onChange={(e) => setInicio(e.target.value)}
            aria-label="Data início"
            className="rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3 py-2 text-xs text-slate-200 focus:border-indigo-500 focus:outline-none"
          />

          <input
            type="date"
            value={fim}
            onChange={(e) => setFim(e.target.value)}
            aria-label="Data fim"
            className="rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3 py-2 text-xs text-slate-200 focus:border-indigo-500 focus:outline-none"
          />

          <div className="flex items-center gap-1.5">
            <button
              type="button"
              onClick={() => applyPreset('this_month')}
              className="flex-1 rounded-xl border border-[#1E293B] bg-[#0B0F19] px-2 py-2 text-[11px] font-medium text-slate-300 hover:border-slate-700 hover:text-white"
            >
              Mês
            </button>
            <button
              type="button"
              onClick={() => applyPreset('last_month')}
              className="flex-1 rounded-xl border border-[#1E293B] bg-[#0B0F19] px-2 py-2 text-[11px] font-medium text-slate-300 hover:border-slate-700 hover:text-white"
            >
              Ant.
            </button>
            <button
              type="button"
              onClick={() => applyPreset('all')}
              className="flex-1 rounded-xl border border-[#1E293B] bg-[#0B0F19] px-2 py-2 text-[11px] font-medium text-slate-300 hover:border-slate-700 hover:text-white"
            >
              Tudo
            </button>
            <button
              type="button"
              onClick={clearFilters}
              title="Limpar filtros"
              className="rounded-xl border border-[#1E293B] bg-[#0B0F19] p-2 text-slate-400 hover:text-white"
            >
              <X className="h-3.5 w-3.5" />
            </button>
          </div>
        </div>
      </section>

      {movState.error && <ErrorBanner message={movState.error} onRetry={movState.reload} />}

      {/* Table */}
      <section className="overflow-hidden rounded-xl border border-[#1E293B] bg-[#121824]">
        {movState.loading ? (
          <TableRowsSkeleton rows={7} />
        ) : items.length === 0 ? (
          <div className="p-8">
            <EmptyState
              icon={<Filter className="h-5 w-5" />}
              title="Nenhuma transação encontrada"
              description="Ajuste os filtros aplicados ou cadastre uma nova movimentação financeira."
              action={
                <button
                  type="button"
                  onClick={onOpenNewTransaction}
                  className="inline-flex items-center gap-1.5 rounded-xl bg-indigo-600 px-4 py-2 text-xs font-semibold text-white hover:bg-indigo-500"
                >
                  <Plus className="h-3.5 w-3.5" />
                  Nova Transação
                </button>
              }
            />
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead>
                <tr className="border-b border-[#1E293B] bg-[#0D121F]/70 text-[11px] font-medium text-slate-500 uppercase">
                  <th className="px-5 py-3">Descrição</th>
                  <th className="px-4 py-3">Categoria</th>
                  <th className="px-4 py-3">Conta / Pagamento</th>
                  <th className="px-4 py-3">Data</th>
                  <th className="px-4 py-3">Status</th>
                  <th className="px-4 py-3 text-right">Valor</th>
                  <th className="px-5 py-3 text-right">Ações</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[#1E293B]/60">
                {items.map((m) => {
                  const isBusy = busyId === m.id;
                  return (
                    <tr
                      key={m.id}
                      className={`transition-colors hover:bg-[#161E2E]/60 ${
                        m.status === 'CANCELADA' ? 'opacity-55' : ''
                      }`}
                    >
                      <td className="px-5 py-3.5">
                        <div className="flex items-start gap-2.5">
                          <div
                            className={`mt-0.5 flex h-7 w-7 shrink-0 items-center justify-center rounded-lg ${
                              m.tipo === 'ENTRADA'
                                ? 'bg-emerald-500/10 text-emerald-400'
                                : 'bg-red-500/10 text-red-400'
                            }`}
                          >
                            {m.tipo === 'ENTRADA' ? (
                              <ArrowUpRight className="h-3.5 w-3.5" />
                            ) : (
                              <ArrowDownLeft className="h-3.5 w-3.5" />
                            )}
                          </div>
                          <div>
                            <div className="font-medium text-slate-100">{m.descricao}</div>
                            {m.observacoes && (
                              <div className="mt-0.5 max-w-xs truncate text-[11px] text-slate-500">
                                {m.observacoes}
                              </div>
                            )}
                          </div>
                        </div>
                      </td>
                      <td className="px-4 py-3.5">
                        <span className="inline-flex items-center gap-1.5 text-slate-300">
                          <span
                            className="h-2 w-2 rounded-full"
                            style={{ backgroundColor: m.categoriaCor || '#64748B' }}
                          />
                          {m.categoriaNome}
                        </span>
                      </td>
                      <td className="px-4 py-3.5">
                        <div className="text-slate-300">{m.contaNome}</div>
                        {m.formaPagamento && (
                          <div className="text-[10px] text-slate-500">{m.formaPagamento}</div>
                        )}
                      </td>
                      <td className="tabular-nums px-4 py-3.5 text-slate-300">
                        <div>{formatDate(m.dataCompetencia)}</div>
                        {m.dataCaixa && m.dataCaixa !== m.dataCompetencia && (
                          <div className="text-[10px] text-slate-500">Caixa: {formatDate(m.dataCaixa)}</div>
                        )}
                      </td>
                      <td className="px-4 py-3.5">
                        <Badge
                          tone={
                            m.status === 'EFETIVADA'
                              ? 'emerald'
                              : m.status === 'PENDENTE'
                                ? 'amber'
                                : 'neutral'
                          }
                        >
                          {m.status === 'EFETIVADA'
                            ? 'Efetivada'
                            : m.status === 'PENDENTE'
                              ? 'Pendente'
                              : 'Cancelada'}
                        </Badge>
                      </td>
                      <td
                        className={`tabular-nums px-4 py-3.5 text-right text-sm font-semibold ${
                          m.status === 'CANCELADA'
                            ? 'text-slate-500 line-through'
                            : m.tipo === 'ENTRADA'
                              ? 'text-emerald-400'
                              : 'text-red-400'
                        }`}
                      >
                        {m.tipo === 'ENTRADA' ? '+' : '-'} {formatCurrency(m.valor)}
                      </td>
                      <td className="px-5 py-3.5 text-right">
                        {m.status !== 'CANCELADA' && (
                          <div className="inline-flex items-center justify-end gap-1">
                            {m.status === 'PENDENTE' && (
                              <button
                                type="button"
                                disabled={isBusy}
                                onClick={() => handleEfetivar(m)}
                                title="Efetivar lançamento"
                                className="rounded-lg p-1.5 text-emerald-400 transition-colors hover:bg-emerald-500/15"
                              >
                                <CheckCircle2 className="h-4 w-4" />
                              </button>
                            )}
                            <button
                              type="button"
                              disabled={isBusy}
                              onClick={() => onEditTransaction(m)}
                              title="Editar"
                              className="rounded-lg p-1.5 text-slate-400 transition-colors hover:bg-[#1E293B] hover:text-slate-100"
                            >
                              <Pencil className="h-3.5 w-3.5" />
                            </button>
                            <button
                              type="button"
                              disabled={isBusy}
                              onClick={() => handleCancelar(m)}
                              title="Cancelar"
                              className="rounded-lg p-1.5 text-slate-400 transition-colors hover:bg-red-500/15 hover:text-red-400"
                            >
                              <Ban className="h-3.5 w-3.5" />
                            </button>
                          </div>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  );
}
