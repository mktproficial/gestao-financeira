import {
  Wallet,
  TrendingUp,
  TrendingDown,
  Scale,
  CreditCard,
  PiggyBank,
  ArrowUpRight,
  ArrowDownLeft,
  ChevronRight,
  Plus,
  Repeat,
  Landmark,
} from 'lucide-react';
import {
  ResponsiveContainer,
  ComposedChart,
  Bar,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
} from 'recharts';
import { api } from '../lib/api';
import {
  accountTypeLabel,
  formatCompactCurrency,
  formatCurrency,
  formatDate,
  formatPercent,
} from '../lib/format';
import { useAsyncData } from '../hooks/useAsyncData';
import { KpiCardSkeleton, Skeleton, TableRowsSkeleton } from '../components/ui/Skeleton';
import { ProgressBar } from '../components/ui/ProgressBar';
import { Badge } from '../components/ui/Badge';
import { EmptyState } from '../components/ui/EmptyState';
import { ErrorBanner } from '../components/ui/ErrorBanner';
import type { NavPage } from '../components/layout/AppShell';
import type { Movimentacao, YearMonthState } from '../types/finance';

interface DashboardPageProps {
  yearMonth: YearMonthState;
  refreshKey: number;
  onNavigate: (page: NavPage) => void;
  onOpenNewTransaction: () => void;
  onEditTransaction: (mov: Movimentacao) => void;
  onOpenTransfer: () => void;
}

export function DashboardPage({
  yearMonth,
  refreshKey,
  onNavigate,
  onOpenNewTransaction,
  onEditTransaction,
  onOpenTransfer,
}: DashboardPageProps) {
  const resumoState = useAsyncData(
    () => api.dashboard.resumo(yearMonth.ano, yearMonth.mes, false),
    [yearMonth.ano, yearMonth.mes, refreshKey]
  );

  const evolucaoState = useAsyncData(
    () => api.dashboard.evolucao(6, yearMonth.ano, yearMonth.mes, false),
    [yearMonth.ano, yearMonth.mes, refreshKey]
  );

  const d = resumoState.data;
  const evolucao = evolucaoState.data ?? [];

  if (resumoState.error) {
    return <ErrorBanner message={resumoState.error} onRetry={resumoState.reload} />;
  }

  return (
    <div className="space-y-6">
      {/* Row 1: 4 Primary KPI Cards */}
      <section className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
        {resumoState.loading || !d ? (
          <>
            <KpiCardSkeleton />
            <KpiCardSkeleton />
            <KpiCardSkeleton />
            <KpiCardSkeleton />
          </>
        ) : (
          <>
            <div className="rounded-xl border border-[#1E293B] bg-[#121824] p-5 transition-colors hover:border-slate-700/80">
              <div className="flex items-center justify-between">
                <span className="text-xs font-medium text-slate-400">Saldo em Contas</span>
                <div className="flex h-8 w-8 items-center justify-center rounded-lg border border-indigo-500/20 bg-indigo-500/10 text-indigo-400">
                  <Wallet className="h-4 w-4" />
                </div>
              </div>
              <div className="tabular-nums mt-3 text-2xl font-bold tracking-tight text-slate-100">
                {formatCurrency(d.saldoContas)}
              </div>
              <div className="mt-2 flex items-center justify-between text-[11px] text-slate-400">
                <span>Patrimônio líquido</span>
                <span className="tabular-nums font-medium text-slate-300">
                  {formatCurrency(d.patrimonioLiquido)}
                </span>
              </div>
            </div>

            <div className="rounded-xl border border-[#1E293B] bg-[#121824] p-5 transition-colors hover:border-slate-700/80">
              <div className="flex items-center justify-between">
                <span className="text-xs font-medium text-slate-400">Receitas do Mês</span>
                <div className="flex h-8 w-8 items-center justify-center rounded-lg border border-emerald-500/20 bg-emerald-500/10 text-emerald-400">
                  <TrendingUp className="h-4 w-4" />
                </div>
              </div>
              <div className="tabular-nums mt-3 text-2xl font-bold tracking-tight text-emerald-400">
                {formatCurrency(d.entradasMes)}
              </div>
              <div className="mt-2 flex items-center justify-between text-[11px] text-slate-400">
                <span>Reservas acumuladas</span>
                <span className="tabular-nums font-medium text-violet-300">
                  {formatCurrency(d.totalReservas)}
                </span>
              </div>
            </div>

            <div className="rounded-xl border border-[#1E293B] bg-[#121824] p-5 transition-colors hover:border-slate-700/80">
              <div className="flex items-center justify-between">
                <span className="text-xs font-medium text-slate-400">Despesas do Mês</span>
                <div className="flex h-8 w-8 items-center justify-center rounded-lg border border-red-500/20 bg-red-500/10 text-red-400">
                  <TrendingDown className="h-4 w-4" />
                </div>
              </div>
              <div className="tabular-nums mt-3 text-2xl font-bold tracking-tight text-red-400">
                {formatCurrency(d.despesasMes)}
              </div>
              <div className="mt-2 flex items-center justify-between text-[11px] text-slate-400">
                <span>Faturas em aberto</span>
                <span className="tabular-nums font-medium text-slate-300">
                  {formatCurrency(d.faturasAbertas)}
                </span>
              </div>
            </div>

            <div className="rounded-xl border border-[#1E293B] bg-[#121824] p-5 transition-colors hover:border-slate-700/80">
              <div className="flex items-center justify-between">
                <span className="text-xs font-medium text-slate-400">Balanço Mensal</span>
                <div
                  className={`flex h-8 w-8 items-center justify-center rounded-lg border ${
                    d.resultadoMes >= 0
                      ? 'border-emerald-500/20 bg-emerald-500/10 text-emerald-400'
                      : 'border-red-500/20 bg-red-500/10 text-red-400'
                  }`}
                >
                  <Scale className="h-4 w-4" />
                </div>
              </div>
              <div
                className={`tabular-nums mt-3 text-2xl font-bold tracking-tight ${
                  d.resultadoMes >= 0 ? 'text-slate-100' : 'text-red-400'
                }`}
              >
                {d.resultadoMes > 0 ? '+' : ''}
                {formatCurrency(d.resultadoMes)}
              </div>
              <div className="mt-2 flex items-center justify-between text-[11px] text-slate-400">
                <span>Taxa de economia</span>
                <Badge tone={d.taxaPoupanca >= 20 ? 'emerald' : d.taxaPoupanca >= 0 ? 'indigo' : 'red'}>
                  {formatPercent(d.taxaPoupanca)}
                </Badge>
              </div>
            </div>
          </>
        )}
      </section>

      {/* Row 2: Evolution Chart + Spending by Category */}
      <section className="grid grid-cols-1 gap-5 lg:grid-cols-12">
        <div className="rounded-xl border border-[#1E293B] bg-[#121824] p-5 lg:col-span-8">
          <div className="mb-5 flex flex-wrap items-center justify-between gap-2">
            <div>
              <h2 className="text-sm font-semibold text-slate-100">Evolução Financeira</h2>
              <p className="text-xs text-slate-400">Receitas, despesas e resultado nos últimos 6 meses</p>
            </div>
            <div className="flex items-center gap-4 text-[11px] text-slate-400">
              <span className="flex items-center gap-1.5">
                <span className="h-2 w-2 rounded-full bg-emerald-500" />
                Receitas
              </span>
              <span className="flex items-center gap-1.5">
                <span className="h-2 w-2 rounded-full bg-red-500" />
                Despesas
              </span>
              <span className="flex items-center gap-1.5">
                <span className="h-2 w-2 rounded-full bg-indigo-400" />
                Saldo
              </span>
            </div>
          </div>

          {evolucaoState.loading ? (
            <Skeleton className="h-64 w-full" />
          ) : (
            <div className="h-64 w-full">
              <ResponsiveContainer width="100%" height="100%">
                <ComposedChart data={evolucao} margin={{ top: 6, right: 6, left: -12, bottom: 0 }}>
                  <CartesianGrid stroke="#1E293B" strokeDasharray="3 3" vertical={false} />
                  <XAxis
                    dataKey="label"
                    stroke="#64748B"
                    fontSize={11}
                    tickLine={false}
                    axisLine={false}
                  />
                  <YAxis
                    stroke="#64748B"
                    fontSize={11}
                    tickLine={false}
                    axisLine={false}
                    tickFormatter={(v) => formatCompactCurrency(Number(v))}
                  />
                  <Tooltip
                    cursor={{ fill: '#1E293B', opacity: 0.35 }}
                    contentStyle={{
                      backgroundColor: '#0B0F19',
                      borderColor: '#1E293B',
                      borderRadius: '12px',
                      fontSize: '12px',
                      color: '#F1F5F9',
                    }}
                    formatter={(val: number, name: string) => [
                      formatCurrency(val),
                      name === 'entradas' ? 'Receitas' : name === 'despesas' ? 'Despesas' : 'Resultado',
                    ]}
                  />
                  <Bar dataKey="entradas" fill="#10B981" radius={[5, 5, 0, 0]} maxBarSize={24} />
                  <Bar dataKey="despesas" fill="#EF4444" radius={[5, 5, 0, 0]} maxBarSize={24} />
                  <Line
                    type="monotone"
                    dataKey="resultado"
                    stroke="#818CF8"
                    strokeWidth={2}
                    dot={{ r: 3, fill: '#818CF8', strokeWidth: 0 }}
                    activeDot={{ r: 5 }}
                  />
                </ComposedChart>
              </ResponsiveContainer>
            </div>
          )}
        </div>

        {/* Category Breakdown */}
        <div className="flex flex-col rounded-xl border border-[#1E293B] bg-[#121824] p-5 lg:col-span-4">
          <div className="mb-4 flex items-center justify-between">
            <div>
              <h2 className="text-sm font-semibold text-slate-100">Gastos por Categoria</h2>
              <p className="text-xs text-slate-400">Principais despesas do mês</p>
            </div>
            <button
              type="button"
              onClick={() => onNavigate('budgets')}
              className="inline-flex items-center gap-0.5 text-xs font-medium text-indigo-400 hover:text-indigo-300"
            >
              Orçamentos
              <ChevronRight className="h-3.5 w-3.5" />
            </button>
          </div>

          {resumoState.loading || !d ? (
            <div className="space-y-4">
              <Skeleton className="h-10 w-full" />
              <Skeleton className="h-10 w-full" />
              <Skeleton className="h-10 w-full" />
              <Skeleton className="h-10 w-full" />
            </div>
          ) : d.gastosPorCategoria.length === 0 ? (
            <div className="flex flex-1 items-center justify-center">
              <EmptyState
                icon={<TrendingDown className="h-5 w-5" />}
                title="Sem despesas no período"
                description="Registre despesas ou defina orçamentos para visualizar a distribuição por categoria."
              />
            </div>
          ) : (
            <div className="space-y-3.5">
              {d.gastosPorCategoria.slice(0, 6).map((cat) => {
                const share =
                  d.despesasMes > 0 ? Math.min(100, (cat.valorGasto / d.despesasMes) * 100) : 0;
                const percentBar = cat.valorLimite ? cat.percentualConsumido : share;
                const tone =
                  cat.status === 'EXCEDIDO'
                    ? 'red'
                    : cat.status === 'ATENCAO'
                      ? 'amber'
                      : 'custom';
                return (
                  <div key={cat.categoriaId} className="space-y-1.5">
                    <div className="flex items-center justify-between gap-2 text-xs">
                      <div className="flex min-w-0 items-center gap-2">
                        <span
                          className="h-2.5 w-2.5 shrink-0 rounded-full"
                          style={{ backgroundColor: cat.categoriaCor }}
                        />
                        <span className="truncate font-medium text-slate-200">{cat.categoriaNome}</span>
                      </div>
                      <div className="tabular-nums shrink-0 text-right">
                        <span className="font-semibold text-slate-100">{formatCurrency(cat.valorGasto)}</span>
                        {cat.valorLimite && (
                          <span className="text-[11px] text-slate-500">
                            {' '}
                            / {formatCompactCurrency(cat.valorLimite)}
                          </span>
                        )}
                      </div>
                    </div>
                    <ProgressBar
                      percent={percentBar}
                      tone={tone}
                      customColor={cat.categoriaCor}
                    />
                  </div>
                );
              })}
            </div>
          )}
        </div>
      </section>

      {/* Row 3: Accounts, Credit Cards & Savings Goals */}
      <section className="grid grid-cols-1 gap-5 md:grid-cols-3">
        {/* Accounts */}
        <div className="flex flex-col rounded-xl border border-[#1E293B] bg-[#121824] p-5">
          <div className="mb-4 flex items-center justify-between">
            <div className="flex items-center gap-2">
              <Landmark className="h-4 w-4 text-indigo-400" />
              <h2 className="text-sm font-semibold text-slate-100">Contas &amp; Carteiras</h2>
            </div>
            <div className="flex items-center gap-2">
              <button
                type="button"
                onClick={onOpenTransfer}
                title="Transferir"
                className="rounded-lg p-1 text-slate-400 transition-colors hover:bg-[#1E293B] hover:text-slate-200"
              >
                <Repeat className="h-3.5 w-3.5" />
              </button>
              <button
                type="button"
                onClick={() => onNavigate('settings')}
                className="text-xs font-medium text-indigo-400 hover:text-indigo-300"
              >
                Gerenciar
              </button>
            </div>
          </div>

          {resumoState.loading || !d ? (
            <div className="space-y-3">
              <Skeleton className="h-12 w-full" />
              <Skeleton className="h-12 w-full" />
            </div>
          ) : d.contas.length === 0 ? (
            <EmptyState
              icon={<Wallet className="h-5 w-5" />}
              title="Nenhuma conta cadastrada"
              description="Cadastre sua conta corrente, carteira ou conta digital para acompanhar saldos."
              action={
                <button
                  type="button"
                  onClick={() => onNavigate('settings')}
                  className="rounded-lg bg-indigo-600 px-3 py-1.5 text-xs font-semibold text-white hover:bg-indigo-500"
                >
                  Adicionar Conta
                </button>
              }
            />
          ) : (
            <div className="space-y-2.5">
              {d.contas.map((c) => (
                <div
                  key={c.id}
                  className="flex items-center justify-between gap-3 rounded-xl border border-[#1E293B]/80 bg-[#0B0F19]/60 px-3.5 py-2.5"
                >
                  <div className="min-w-0">
                    <div className="truncate text-xs font-semibold text-slate-200">{c.nome}</div>
                    <div className="truncate text-[11px] text-slate-500">
                      {c.instituicao || accountTypeLabel(c.tipo)}
                    </div>
                  </div>
                  <div
                    className={`tabular-nums shrink-0 text-sm font-semibold ${
                      c.saldoAtual < 0 ? 'text-red-400' : 'text-slate-100'
                    }`}
                  >
                    {formatCurrency(c.saldoAtual)}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Credit Cards */}
        <div className="flex flex-col rounded-xl border border-[#1E293B] bg-[#121824] p-5">
          <div className="mb-4 flex items-center justify-between">
            <div className="flex items-center gap-2">
              <CreditCard className="h-4 w-4 text-sky-400" />
              <h2 className="text-sm font-semibold text-slate-100">Cartões de Crédito</h2>
            </div>
            <button
              type="button"
              onClick={() => onNavigate('settings')}
              className="text-xs font-medium text-indigo-400 hover:text-indigo-300"
            >
              Detalhes
            </button>
          </div>

          {resumoState.loading || !d ? (
            <div className="space-y-3">
              <Skeleton className="h-16 w-full" />
              <Skeleton className="h-16 w-full" />
            </div>
          ) : d.cartoes.length === 0 ? (
            <EmptyState
              icon={<CreditCard className="h-5 w-5" />}
              title="Nenhum cartão ativo"
              description="Cadastre seus cartões para controlar faturas e limite disponível."
              action={
                <button
                  type="button"
                  onClick={() => onNavigate('settings')}
                  className="rounded-lg border border-[#1E293B] bg-[#0B0F19] px-3 py-1.5 text-xs font-medium text-slate-200 hover:border-slate-700"
                >
                  Cadastrar Cartão
                </button>
              }
            />
          ) : (
            <div className="space-y-3">
              {d.cartoes.map((card) => {
                const usedPct =
                  card.limiteTotal > 0 ? (card.faturaAbertaTotal / card.limiteTotal) * 100 : 0;
                return (
                  <div
                    key={card.id}
                    className="space-y-2 rounded-xl border border-[#1E293B]/80 bg-[#0B0F19]/60 p-3.5"
                  >
                    <div className="flex items-center justify-between gap-2">
                      <div className="min-w-0">
                        <div className="truncate text-xs font-semibold text-slate-200">{card.nome}</div>
                        <div className="text-[11px] text-slate-500">
                          Fecha dia {card.diaFechamento} • Vence dia {card.diaVencimento}
                        </div>
                      </div>
                      <div className="tabular-nums text-right">
                        <div className="text-xs font-semibold text-slate-100">
                          {formatCurrency(card.faturaAbertaTotal)}
                        </div>
                        <div className="text-[10px] text-slate-500">
                          Disp: {formatCompactCurrency(card.limiteDisponivel)}
                        </div>
                      </div>
                    </div>
                    <ProgressBar
                      percent={usedPct}
                      tone={usedPct > 85 ? 'red' : usedPct > 60 ? 'amber' : 'indigo'}
                    />
                  </div>
                );
              })}
            </div>
          )}
        </div>

        {/* Savings Reserves / Goals */}
        <div className="flex flex-col rounded-xl border border-[#1E293B] bg-[#121824] p-5">
          <div className="mb-4 flex items-center justify-between">
            <div className="flex items-center gap-2">
              <PiggyBank className="h-4 w-4 text-violet-400" />
              <h2 className="text-sm font-semibold text-slate-100">Metas de Economia</h2>
            </div>
            <button
              type="button"
              onClick={() => onNavigate('budgets')}
              className="text-xs font-medium text-indigo-400 hover:text-indigo-300"
            >
              Ver Metas
            </button>
          </div>

          {resumoState.loading || !d ? (
            <div className="space-y-3">
              <Skeleton className="h-16 w-full" />
              <Skeleton className="h-16 w-full" />
            </div>
          ) : d.reservas.length === 0 ? (
            <EmptyState
              icon={<PiggyBank className="h-5 w-5" />}
              title="Nenhuma reserva criada"
              description="Crie metas de economia como reserva de emergência ou viagens."
              action={
                <button
                  type="button"
                  onClick={() => onNavigate('budgets')}
                  className="rounded-lg border border-violet-500/30 bg-violet-500/15 px-3 py-1.5 text-xs font-medium text-violet-200 hover:bg-violet-500/25"
                >
                  Criar Meta
                </button>
              }
            />
          ) : (
            <div className="space-y-3">
              {d.reservas.slice(0, 4).map((res) => (
                <div
                  key={res.id}
                  className="space-y-2 rounded-xl border border-[#1E293B]/80 bg-[#0B0F19]/60 p-3.5"
                >
                  <div className="flex items-center justify-between gap-2">
                    <span className="truncate text-xs font-semibold text-slate-200">{res.nome}</span>
                    <span className="tabular-nums text-xs font-semibold text-violet-300">
                      {formatCurrency(res.saldo)}
                    </span>
                  </div>
                  <ProgressBar percent={res.percentualAtingido} tone="violet" />
                  <div className="flex items-center justify-between text-[11px] text-slate-500">
                    <span>{res.objetivoValor ? formatPercent(res.percentualAtingido) : 'Sem meta definida'}</span>
                    {res.objetivoValor && (
                      <span className="tabular-nums">Meta: {formatCurrency(res.objetivoValor)}</span>
                    )}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </section>

      {/* Row 4: Recent Transactions */}
      <section className="overflow-hidden rounded-xl border border-[#1E293B] bg-[#121824]">
        <div className="flex items-center justify-between border-b border-[#1E293B] px-5 py-4">
          <div>
            <h2 className="text-sm font-semibold text-slate-100">Transações Recentes</h2>
            <p className="text-xs text-slate-400">Últimos lançamentos registrados no sistema</p>
          </div>
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={onOpenNewTransaction}
              className="inline-flex items-center gap-1 rounded-lg border border-[#1E293B] bg-[#0B0F19] px-2.5 py-1.5 text-xs font-medium text-slate-200 transition-colors hover:border-slate-700"
            >
              <Plus className="h-3.5 w-3.5" />
              Lançar
            </button>
            <button
              type="button"
              onClick={() => onNavigate('transactions')}
              className="inline-flex items-center gap-0.5 text-xs font-medium text-indigo-400 hover:text-indigo-300"
            >
              Ver todas
              <ChevronRight className="h-3.5 w-3.5" />
            </button>
          </div>
        </div>

        {resumoState.loading || !d ? (
          <TableRowsSkeleton rows={5} />
        ) : d.transacoesRecentes.length === 0 ? (
          <div className="p-6">
            <EmptyState
              icon={<ArrowUpRight className="h-5 w-5" />}
              title="Nenhuma transação ainda"
              description="Adicione sua primeira receita ou despesa para começar a acompanhar seu fluxo financeiro."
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
                <tr className="border-b border-[#1E293B]/80 bg-[#0D121F]/60 text-[11px] font-medium text-slate-500 uppercase">
                  <th className="px-5 py-3">Descrição</th>
                  <th className="px-4 py-3">Categoria</th>
                  <th className="px-4 py-3">Conta</th>
                  <th className="px-4 py-3">Data</th>
                  <th className="px-4 py-3">Status</th>
                  <th className="px-5 py-3 text-right">Valor</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[#1E293B]/60">
                {d.transacoesRecentes.map((m) => (
                  <tr
                    key={m.id}
                    onClick={() => m.status !== 'CANCELADA' && onEditTransaction(m)}
                    className={`transition-colors hover:bg-[#161E2E]/60 ${
                      m.status !== 'CANCELADA' ? 'cursor-pointer' : 'opacity-60'
                    }`}
                  >
                    <td className="px-5 py-3">
                      <div className="flex items-center gap-2.5">
                        <div
                          className={`flex h-7 w-7 shrink-0 items-center justify-center rounded-lg ${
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
                        <span className="font-medium text-slate-200">{m.descricao}</span>
                      </div>
                    </td>
                    <td className="px-4 py-3 text-slate-400">
                      <span className="inline-flex items-center gap-1.5">
                        <span
                          className="h-2 w-2 rounded-full"
                          style={{ backgroundColor: m.categoriaCor || '#64748B' }}
                        />
                        {m.categoriaNome}
                      </span>
                    </td>
                    <td className="px-4 py-3 text-slate-400">{m.contaNome}</td>
                    <td className="tabular-nums px-4 py-3 text-slate-400">{formatDate(m.dataCompetencia)}</td>
                    <td className="px-4 py-3">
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
                      className={`tabular-nums px-5 py-3 text-right font-semibold ${
                        m.status === 'CANCELADA'
                          ? 'text-slate-500 line-through'
                          : m.tipo === 'ENTRADA'
                            ? 'text-emerald-400'
                            : 'text-red-400'
                      }`}
                    >
                      {m.tipo === 'ENTRADA' ? '+' : '-'} {formatCurrency(m.valor)}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  );
}
