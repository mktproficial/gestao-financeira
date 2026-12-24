import { useCallback, useEffect, useState } from 'react';
import { Loader2 } from 'lucide-react';
import { AuthProvider, useAuth } from './contexts/AuthContext';
import { ToastProvider } from './contexts/ToastContext';
import { AppShell, type NavPage } from './components/layout/AppShell';
import { TransactionModal } from './components/transactions/TransactionModal';
import { TransferModal } from './components/transactions/TransferModal';
import { LoginPage } from './pages/LoginPage';
import { DashboardPage } from './pages/DashboardPage';
import { TransactionsPage } from './pages/TransactionsPage';
import { BudgetsPage } from './pages/BudgetsPage';
import { SettingsPage } from './pages/SettingsPage';
import { api } from './lib/api';
import { currentYearMonth } from './lib/format';
import { useAsyncData } from './hooks/useAsyncData';
import type { Movimentacao, YearMonthState } from './types/finance';

function AuthenticatedWorkspace() {
  const { perfil, logout } = useAuth();
  const [page, setPage] = useState<NavPage>('dashboard');
  const [yearMonth, setYearMonth] = useState<YearMonthState>(currentYearMonth);
  const [refreshKey, setRefreshKey] = useState(0);

  const [txModalOpen, setTxModalOpen] = useState(false);
  const [editingTx, setEditingTx] = useState<Movimentacao | null>(null);
  const [transferModalOpen, setTransferModalOpen] = useState(false);

  const refreshAll = useCallback(() => {
    setRefreshKey((k) => k + 1);
  }, []);

  const contasState = useAsyncData(() => api.contas.listar(), [refreshKey]);
  const cartoesState = useAsyncData(() => api.cartoes.listar(), [refreshKey]);
  const categoriasState = useAsyncData(() => api.categorias.listar(), [refreshKey]);

  const contas = contasState.data ?? [];
  const cartoes = cartoesState.data ?? [];
  const categorias = categoriasState.data ?? [];

  const openNewTransaction = useCallback(() => {
    setEditingTx(null);
    setTxModalOpen(true);
  }, []);

  const openEditTransaction = useCallback((mov: Movimentacao) => {
    setEditingTx(mov);
    setTxModalOpen(true);
  }, []);

  // Keyboard shortcut: press 'n' outside inputs to quickly add a transaction
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key.toLowerCase() !== 'n' || e.metaKey || e.ctrlKey || e.altKey) return;
      const tag = (e.target as HTMLElement | null)?.tagName;
      if (tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT') return;
      if (txModalOpen || transferModalOpen) return;
      e.preventDefault();
      openNewTransaction();
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [openNewTransaction, txModalOpen, transferModalOpen]);

  if (!perfil) return null;

  return (
    <AppShell
      page={page}
      onNavigate={setPage}
      yearMonth={yearMonth}
      onChangeYearMonth={setYearMonth}
      perfil={perfil}
      onLogout={logout}
      onOpenNewTransaction={openNewTransaction}
      onOpenTransfer={() => setTransferModalOpen(true)}
    >
      {page === 'dashboard' && (
        <DashboardPage
          yearMonth={yearMonth}
          refreshKey={refreshKey}
          onNavigate={setPage}
          onOpenNewTransaction={openNewTransaction}
          onEditTransaction={openEditTransaction}
          onOpenTransfer={() => setTransferModalOpen(true)}
        />
      )}

      {page === 'transactions' && (
        <TransactionsPage
          contas={contas}
          categorias={categorias}
          refreshKey={refreshKey}
          onRefreshAll={refreshAll}
          onOpenNewTransaction={openNewTransaction}
          onEditTransaction={openEditTransaction}
        />
      )}

      {page === 'budgets' && (
        <BudgetsPage
          yearMonth={yearMonth}
          contas={contas}
          refreshKey={refreshKey}
          onRefreshAll={refreshAll}
        />
      )}

      {page === 'settings' && (
        <SettingsPage
          contas={contas}
          cartoes={cartoes}
          categorias={categorias}
          onRefreshAll={refreshAll}
        />
      )}

      <TransactionModal
        open={txModalOpen}
        onClose={() => setTxModalOpen(false)}
        editing={editingTx}
        contas={contas}
        categorias={categorias}
        onSaved={refreshAll}
      />

      <TransferModal
        open={transferModalOpen}
        onClose={() => setTransferModalOpen(false)}
        contas={contas}
        onSaved={refreshAll}
      />
    </AppShell>
  );
}

function RootGate() {
  const { checking, authenticated } = useAuth();

  if (checking) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-[#0B0F19] text-slate-400">
        <div className="flex items-center gap-2.5 text-sm">
          <Loader2 className="h-4 w-4 animate-spin text-indigo-400" />
          Carregando painel financeiro...
        </div>
      </div>
    );
  }

  return authenticated ? <AuthenticatedWorkspace /> : <LoginPage />;
}

export default function App() {
  return (
    <ToastProvider>
      <AuthProvider>
        <RootGate />
      </AuthProvider>
    </ToastProvider>
  );
}
