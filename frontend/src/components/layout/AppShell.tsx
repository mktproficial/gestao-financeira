import { useState, type ReactNode } from 'react';
import {
  LayoutDashboard,
  ArrowLeftRight,
  Target,
  Settings,
  Plus,
  ChevronLeft,
  ChevronRight,
  LogOut,
  Menu,
  X,
  Repeat,
  Landmark,
} from 'lucide-react';
import { formatMonthYear, shiftYearMonth } from '../../lib/format';
import type { Perfil, YearMonthState } from '../../types/finance';

export type NavPage = 'dashboard' | 'transactions' | 'budgets' | 'settings';

interface AppShellProps {
  page: NavPage;
  onNavigate: (page: NavPage) => void;
  yearMonth: YearMonthState;
  onChangeYearMonth: (ym: YearMonthState) => void;
  perfil: Perfil;
  onLogout: () => void;
  onOpenNewTransaction: () => void;
  onOpenTransfer: () => void;
  children: ReactNode;
}

const NAV_ITEMS: { id: NavPage; label: string; icon: typeof LayoutDashboard }[] = [
  { id: 'dashboard', label: 'Visão Geral', icon: LayoutDashboard },
  { id: 'transactions', label: 'Transações', icon: ArrowLeftRight },
  { id: 'budgets', label: 'Orçamentos & Metas', icon: Target },
  { id: 'settings', label: 'Contas & Ajustes', icon: Settings },
];

const PAGE_TITLES: Record<NavPage, { title: string; subtitle: string; showMonthNav: boolean }> = {
  dashboard: {
    title: 'Visão Geral',
    subtitle: 'Resumo consolidado do seu patrimônio e fluxo financeiro',
    showMonthNav: true,
  },
  transactions: {
    title: 'Transações',
    subtitle: 'Histórico completo de receitas, despesas e conciliação',
    showMonthNav: false,
  },
  budgets: {
    title: 'Orçamentos & Metas',
    subtitle: 'Controle mensal por categoria e acompanhamento de reservas',
    showMonthNav: true,
  },
  settings: {
    title: 'Contas & Ajustes',
    subtitle: 'Gerencie contas bancárias, cartões, categorias e seu perfil',
    showMonthNav: false,
  },
};

export function AppShell({
  page,
  onNavigate,
  yearMonth,
  onChangeYearMonth,
  perfil,
  onLogout,
  onOpenNewTransaction,
  onOpenTransfer,
  children,
}: AppShellProps) {
  const [mobileOpen, setMobileOpen] = useState(false);
  const meta = PAGE_TITLES[page];

  const handleNav = (target: NavPage) => {
    onNavigate(target);
    setMobileOpen(false);
  };

  const sidebarContent = (
    <div className="flex h-full flex-col justify-between bg-[#0D121F] px-3.5 py-5">
      <div>
        <div className="mb-7 flex items-center gap-2.5 px-2.5">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl border border-indigo-500/30 bg-indigo-500/15 text-indigo-400">
            <Landmark className="h-4 w-4" />
          </div>
          <div>
            <div className="text-sm font-semibold tracking-tight text-slate-100">FinLedger</div>
            <div className="text-[11px] text-slate-500">Gestão Pessoal</div>
          </div>
        </div>

        <nav className="space-y-1">
          {NAV_ITEMS.map((item) => {
            const Icon = item.icon;
            const active = page === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => handleNav(item.id)}
                className={`flex w-full items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition-all ${
                  active
                    ? 'border border-[#1E293B] bg-[#161E2E] text-slate-100 shadow-sm'
                    : 'border border-transparent text-slate-400 hover:bg-[#121824] hover:text-slate-200'
                }`}
              >
                <Icon className={`h-4 w-4 ${active ? 'text-indigo-400' : 'text-slate-500'}`} />
                <span>{item.label}</span>
              </button>
            );
          })}
        </nav>

        <div className="mt-7 border-t border-[#1E293B]/80 pt-5">
          <p className="mb-2.5 px-3 text-[10px] font-semibold tracking-wider text-slate-500 uppercase">
            Ações Rápidas
          </p>
          <div className="space-y-1.5">
            <button
              type="button"
              onClick={() => {
                setMobileOpen(false);
                onOpenNewTransaction();
              }}
              className="flex w-full items-center gap-2.5 rounded-xl bg-indigo-600 px-3 py-2.5 text-xs font-semibold text-white transition-colors hover:bg-indigo-500"
            >
              <Plus className="h-4 w-4" />
              Nova Transação
            </button>
            <button
              type="button"
              onClick={() => {
                setMobileOpen(false);
                onOpenTransfer();
              }}
              className="flex w-full items-center gap-2.5 rounded-xl border border-[#1E293B] bg-[#121824] px-3 py-2 text-xs font-medium text-slate-300 transition-colors hover:border-slate-700 hover:text-slate-100"
            >
              <Repeat className="h-3.5 w-3.5 text-slate-400" />
              Transferir entre contas
            </button>
          </div>
        </div>
      </div>

      <div className="border-t border-[#1E293B] pt-4">
        <div className="flex items-center justify-between gap-2 rounded-xl border border-[#1E293B]/80 bg-[#121824] px-3 py-2.5">
          <div className="min-w-0">
            <div className="truncate text-xs font-semibold text-slate-200">
              {perfil.apelido || perfil.nome}
            </div>
            <div className="truncate text-[11px] text-slate-500">@{perfil.username} • BRL</div>
          </div>
          <button
            type="button"
            onClick={onLogout}
            title="Encerrar sessão"
            className="rounded-lg p-1.5 text-slate-400 transition-colors hover:bg-[#1E293B] hover:text-red-400"
          >
            <LogOut className="h-4 w-4" />
          </button>
        </div>
      </div>
    </div>
  );

  return (
    <div className="flex min-h-screen bg-[#0B0F19] text-slate-100">
      {/* Desktop Sidebar */}
      <aside className="hidden w-64 shrink-0 border-r border-[#1E293B] lg:block">
        <div className="sticky top-0 h-screen">{sidebarContent}</div>
      </aside>

      {/* Mobile Drawer */}
      {mobileOpen && (
        <div className="fixed inset-0 z-50 flex lg:hidden">
          <div className="fixed inset-0 bg-black/70 backdrop-blur-sm" onClick={() => setMobileOpen(false)} />
          <div className="relative z-10 w-64 border-r border-[#1E293B]">
            <button
              type="button"
              onClick={() => setMobileOpen(false)}
              className="absolute top-4 right-3 rounded-lg p-1.5 text-slate-400 hover:bg-[#1E293B] hover:text-slate-100"
            >
              <X className="h-4 w-4" />
            </button>
            {sidebarContent}
          </div>
        </div>
      )}

      {/* Main Content */}
      <div className="flex min-w-0 flex-1 flex-col">
        <header className="sticky top-0 z-30 border-b border-[#1E293B] bg-[#0B0F19]/90 backdrop-blur-md">
          <div className="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-3 px-4 py-3.5 sm:px-6 lg:px-8">
            <div className="flex items-center gap-3">
              <button
                type="button"
                onClick={() => setMobileOpen(true)}
                className="rounded-lg border border-[#1E293B] bg-[#121824] p-2 text-slate-300 hover:text-white lg:hidden"
                aria-label="Abrir menu"
              >
                <Menu className="h-4 w-4" />
              </button>
              <div>
                <h1 className="text-base font-semibold tracking-tight text-slate-100 sm:text-lg">
                  {meta.title}
                </h1>
                <p className="hidden text-xs text-slate-400 sm:block">{meta.subtitle}</p>
              </div>
            </div>

            <div className="flex items-center gap-2.5">
              {meta.showMonthNav && (
                <div className="flex items-center rounded-xl border border-[#1E293B] bg-[#121824] p-1">
                  <button
                    type="button"
                    onClick={() => onChangeYearMonth(shiftYearMonth(yearMonth, -1))}
                    className="rounded-lg p-1.5 text-slate-400 transition-colors hover:bg-[#1E293B] hover:text-slate-100"
                    aria-label="Mês anterior"
                  >
                    <ChevronLeft className="h-4 w-4" />
                  </button>
                  <span className="min-w-[126px] px-2 text-center text-xs font-medium text-slate-200">
                    {formatMonthYear(yearMonth.ano, yearMonth.mes)}
                  </span>
                  <button
                    type="button"
                    onClick={() => onChangeYearMonth(shiftYearMonth(yearMonth, 1))}
                    className="rounded-lg p-1.5 text-slate-400 transition-colors hover:bg-[#1E293B] hover:text-slate-100"
                    aria-label="Próximo mês"
                  >
                    <ChevronRight className="h-4 w-4" />
                  </button>
                </div>
              )}

              <button
                type="button"
                onClick={onOpenNewTransaction}
                className="inline-flex items-center gap-1.5 rounded-xl bg-indigo-600 px-3.5 py-2 text-xs font-semibold text-white transition-colors hover:bg-indigo-500"
              >
                <Plus className="h-4 w-4" />
                <span className="hidden sm:inline">Nova Transação</span>
              </button>
            </div>
          </div>
        </header>

        <main className="mx-auto w-full max-w-7xl flex-1 px-4 py-6 sm:px-6 lg:px-8">
          {children}
        </main>
      </div>
    </div>
  );
}
