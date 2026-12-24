import { useState, type FormEvent } from 'react';
import {
  Landmark,
  CreditCard,
  Tags,
  User,
  Plus,
  Pencil,
  Power,
  Loader2,
  Check,
} from 'lucide-react';
import { api } from '../lib/api';
import {
  ACCOUNT_TYPES,
  accountTypeLabel,
  CATEGORY_COLOR_SWATCHES,
  formatCurrency,
  todayIso,
} from '../lib/format';
import { useAuth } from '../contexts/AuthContext';
import { useToast } from '../contexts/ToastContext';
import { Modal } from '../components/ui/Modal';
import { Badge } from '../components/ui/Badge';
import { ProgressBar } from '../components/ui/ProgressBar';
import { EmptyState } from '../components/ui/EmptyState';
import type {
  CartaoCredito,
  Categoria,
  ContaFinanceira,
  TipoCategoria,
} from '../types/finance';

type SettingsTab = 'contas' | 'cartoes' | 'categorias' | 'perfil';

interface SettingsPageProps {
  contas: ContaFinanceira[];
  cartoes: CartaoCredito[];
  categorias: Categoria[];
  onRefreshAll: () => void;
}

export function SettingsPage({ contas, cartoes, categorias, onRefreshAll }: SettingsPageProps) {
  const { perfil, refreshPerfil } = useAuth();
  const toast = useToast();
  const [tab, setTab] = useState<SettingsTab>('contas');

  // Account Modal
  const [accOpen, setAccOpen] = useState(false);
  const [editingAcc, setEditingAcc] = useState<ContaFinanceira | null>(null);
  const [accNome, setAccNome] = useState('');
  const [accTipo, setAccTipo] = useState('CORRENTE');
  const [accInst, setAccInst] = useState('');
  const [accSaldo, setAccSaldo] = useState('0');
  const [accDataRef, setAccDataRef] = useState(todayIso());
  const [accNegativo, setAccNegativo] = useState(false);
  const [savingAcc, setSavingAcc] = useState(false);

  // Card Modal
  const [cardOpen, setCardOpen] = useState(false);
  const [editingCard, setEditingCard] = useState<CartaoCredito | null>(null);
  const [cardNome, setCardNome] = useState('');
  const [cardInst, setCardInst] = useState('');
  const [cardLimite, setCardLimite] = useState('');
  const [cardFech, setCardFech] = useState('10');
  const [cardVenc, setCardVenc] = useState('17');
  const [savingCard, setSavingCard] = useState(false);

  // Category Modal
  const [catFilter, setCatFilter] = useState<TipoCategoria>('DESPESA');
  const [catOpen, setCatOpen] = useState(false);
  const [editingCat, setEditingCat] = useState<Categoria | null>(null);
  const [catNome, setCatNome] = useState('');
  const [catTipo, setCatTipo] = useState<TipoCategoria>('DESPESA');
  const [catCor, setCatCor] = useState('#6366F1');
  const [catLimite, setCatLimite] = useState('');
  const [savingCat, setSavingCat] = useState(false);

  // Profile form
  const [profNome, setProfNome] = useState(perfil?.nome ?? '');
  const [profApelido, setProfApelido] = useState(perfil?.apelido ?? '');
  const [profTel, setProfTel] = useState(perfil?.telefone ?? '');
  const [profObs, setProfObs] = useState(perfil?.observacoes ?? '');
  const [savingProf, setSavingProf] = useState(false);

  // Accounts handlers
  const openNewAccount = () => {
    setEditingAcc(null);
    setAccNome('');
    setAccTipo('DIGITAL');
    setAccInst('');
    setAccSaldo('0');
    setAccDataRef(todayIso());
    setAccNegativo(false);
    setAccOpen(true);
  };

  const openEditAccount = (c: ContaFinanceira) => {
    setEditingAcc(c);
    setAccNome(c.nome);
    setAccTipo(c.tipo);
    setAccInst(c.instituicao ?? '');
    setAccSaldo(String(c.saldoInicial));
    setAccDataRef(c.dataReferenciaSaldo);
    setAccNegativo(c.permiteSaldoNegativo);
    setAccOpen(true);
  };

  const handleSaveAccount = async (e: FormEvent) => {
    e.preventDefault();
    setSavingAcc(true);
    try {
      if (editingAcc) {
        await api.contas.atualizar(editingAcc.id, {
          nome: accNome.trim(),
          tipo: accTipo,
          instituicao: accInst.trim() || null,
          permiteSaldoNegativo: accNegativo,
        });
        toast.success('Conta atualizada.');
      } else {
        const saldoNum = Number(accSaldo.replace(',', '.'));
        await api.contas.criar({
          nome: accNome.trim(),
          tipo: accTipo,
          instituicao: accInst.trim() || null,
          saldoInicial: Number.isFinite(saldoNum) ? Number(saldoNum.toFixed(2)) : 0,
          dataReferenciaSaldo: accDataRef,
          permiteSaldoNegativo: accNegativo,
        });
        toast.success('Conta cadastrada.');
      }
      setAccOpen(false);
      onRefreshAll();
    } catch (err) {
      toast.error(err instanceof Error ? err.message : 'Erro ao salvar conta.');
    } finally {
      setSavingAcc(false);
    }
  };

  const handleToggleAccount = async (c: ContaFinanceira) => {
    try {
      if (c.ativa) {
        await api.contas.desativar(c.id);
        toast.success('Conta desativada.');
      } else {
        await api.contas.reativar(c.id);
        toast.success('Conta reativada.');
      }
      onRefreshAll();
    } catch (err) {
      toast.error(err instanceof Error ? err.message : 'Erro ao atualizar status da conta.');
    }
  };

  // Cards handlers
  const openNewCard = () => {
    setEditingCard(null);
    setCardNome('');
    setCardInst('');
    setCardLimite('');
    setCardFech('10');
    setCardVenc('17');
    setCardOpen(true);
  };

  const openEditCard = (card: CartaoCredito) => {
    setEditingCard(card);
    setCardNome(card.nome);
    setCardInst(card.instituicao ?? '');
    setCardLimite(String(card.limiteTotal));
    setCardFech(String(card.diaFechamento));
    setCardVenc(String(card.diaVencimento));
    setCardOpen(true);
  };

  const handleSaveCard = async (e: FormEvent) => {
    e.preventDefault();
    const limite = Number(cardLimite.replace(',', '.'));
    if (!Number.isFinite(limite) || limite <= 0) {
      toast.error('Informe um limite válido.');
      return;
    }
    setSavingCard(true);
    try {
      const payload = {
        nome: cardNome.trim(),
        instituicao: cardInst.trim() || null,
        limiteTotal: Number(limite.toFixed(2)),
        diaFechamento: Number(cardFech),
        diaVencimento: Number(cardVenc),
        ativo: editingCard ? editingCard.ativo : true,
      };
      if (editingCard) {
        await api.cartoes.atualizar(editingCard.id, payload);
        toast.success('Cartão atualizado.');
      } else {
        await api.cartoes.criar(payload);
        toast.success('Cartão cadastrado.');
      }
      setCardOpen(false);
      onRefreshAll();
    } catch (err) {
      toast.error(err instanceof Error ? err.message : 'Erro ao salvar cartão.');
    } finally {
      setSavingCard(false);
    }
  };

  // Categories handlers
  const openNewCategory = () => {
    setEditingCat(null);
    setCatNome('');
    setCatTipo(catFilter);
    setCatCor(catFilter === 'ENTRADA' ? '#10B981' : '#6366F1');
    setCatLimite('');
    setCatOpen(true);
  };

  const openEditCategory = (cat: Categoria) => {
    setEditingCat(cat);
    setCatNome(cat.nome);
    setCatTipo(cat.tipo);
    setCatCor(cat.cor || '#6366F1');
    setCatLimite(cat.limiteMensal ? String(cat.limiteMensal) : '');
    setCatOpen(true);
  };

  const handleSaveCategory = async (e: FormEvent) => {
    e.preventDefault();
    const limite = catLimite.trim() ? Number(catLimite.replace(',', '.')) : null;
    setSavingCat(true);
    try {
      if (editingCat) {
        await api.categorias.atualizar(editingCat.id, {
          nome: catNome.trim(),
          cor: catCor,
          limiteMensal: limite,
        });
        toast.success('Categoria atualizada.');
      } else {
        await api.categorias.criar({
          nome: catNome.trim(),
          tipo: catTipo,
          cor: catCor,
          limiteMensal: catTipo === 'DESPESA' ? limite : null,
        });
        toast.success('Categoria criada.');
      }
      setCatOpen(false);
      onRefreshAll();
    } catch (err) {
      toast.error(err instanceof Error ? err.message : 'Erro ao salvar categoria.');
    } finally {
      setSavingCat(false);
    }
  };

  const handleToggleCategory = async (cat: Categoria) => {
    try {
      if (cat.ativa) {
        await api.categorias.desativar(cat.id);
        toast.success('Categoria desativada.');
      } else {
        await api.categorias.reativar(cat.id);
        toast.success('Categoria reativada.');
      }
      onRefreshAll();
    } catch (err) {
      toast.error(err instanceof Error ? err.message : 'Erro ao alterar status da categoria.');
    }
  };

  const handleSaveProfile = async (e: FormEvent) => {
    e.preventDefault();
    setSavingProf(true);
    try {
      await api.auth.updatePerfil({
        nome: profNome.trim(),
        apelido: profApelido.trim() || null,
        telefone: profTel.trim() || null,
        observacoes: profObs.trim() || null,
      });
      await refreshPerfil();
      toast.success('Perfil atualizado com sucesso.');
    } catch (err) {
      toast.error(err instanceof Error ? err.message : 'Erro ao atualizar perfil.');
    } finally {
      setSavingProf(false);
    }
  };

  const filteredCategories = categorias.filter((c) => c.tipo === catFilter);

  return (
    <div className="space-y-6">
      {/* Tabs */}
      <div className="flex flex-wrap gap-1.5 rounded-xl border border-[#1E293B] bg-[#121824] p-1.5">
        {([
          { id: 'contas', label: 'Contas Bancárias', icon: Landmark },
          { id: 'cartoes', label: 'Cartões de Crédito', icon: CreditCard },
          { id: 'categorias', label: 'Categorias', icon: Tags },
          { id: 'perfil', label: 'Perfil Principal', icon: User },
        ] as const).map((t) => {
          const Icon = t.icon;
          const active = tab === t.id;
          return (
            <button
              key={t.id}
              type="button"
              onClick={() => setTab(t.id)}
              className={`inline-flex items-center gap-2 rounded-lg px-3.5 py-2 text-xs font-medium transition-all ${
                active
                  ? 'bg-[#1E293B] text-slate-100 shadow-sm'
                  : 'text-slate-400 hover:text-slate-200'
              }`}
            >
              <Icon className={`h-3.5 w-3.5 ${active ? 'text-indigo-400' : 'text-slate-500'}`} />
              {t.label}
            </button>
          );
        })}
      </div>

      {/* TAB: CONTAS */}
      {tab === 'contas' && (
        <section className="space-y-4">
          <div className="flex items-center justify-between">
            <div>
              <h2 className="text-sm font-semibold text-slate-100">Contas &amp; Carteiras</h2>
              <p className="text-xs text-slate-400">Gerencie suas contas bancárias, digitais e dinheiro em espécie</p>
            </div>
            <button
              type="button"
              onClick={openNewAccount}
              className="inline-flex items-center gap-1.5 rounded-xl bg-indigo-600 px-3.5 py-2 text-xs font-semibold text-white hover:bg-indigo-500"
            >
              <Plus className="h-4 w-4" />
              Nova Conta
            </button>
          </div>

          {contas.length === 0 ? (
            <EmptyState
              icon={<Landmark className="h-5 w-5" />}
              title="Nenhuma conta cadastrada"
              description="Crie sua primeira conta para registrar movimentações e acompanhar seu saldo total."
              action={
                <button
                  type="button"
                  onClick={openNewAccount}
                  className="rounded-xl bg-indigo-600 px-4 py-2 text-xs font-semibold text-white hover:bg-indigo-500"
                >
                  Cadastrar Conta
                </button>
              }
            />
          ) : (
            <div className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-3">
              {contas.map((c) => (
                <div
                  key={c.id}
                  className={`flex flex-col justify-between rounded-xl border border-[#1E293B] bg-[#121824] p-5 ${
                    !c.ativa ? 'opacity-60' : ''
                  }`}
                >
                  <div>
                    <div className="flex items-start justify-between gap-2">
                      <div>
                        <div className="flex items-center gap-2">
                          <h3 className="text-sm font-semibold text-slate-100">{c.nome}</h3>
                          <Badge tone={c.ativa ? 'emerald' : 'neutral'}>
                            {c.ativa ? 'Ativa' : 'Inativa'}
                          </Badge>
                        </div>
                        <p className="mt-0.5 text-xs text-slate-400">
                          {accountTypeLabel(c.tipo)}
                          {c.instituicao ? ` • ${c.instituicao}` : ''}
                        </p>
                      </div>
                      <div className="flex items-center gap-1">
                        <button
                          type="button"
                          onClick={() => openEditAccount(c)}
                          title="Editar"
                          className="rounded-lg p-1.5 text-slate-400 hover:bg-[#1E293B] hover:text-slate-100"
                        >
                          <Pencil className="h-3.5 w-3.5" />
                        </button>
                        <button
                          type="button"
                          onClick={() => handleToggleAccount(c)}
                          title={c.ativa ? 'Desativar' : 'Reativar'}
                          className="rounded-lg p-1.5 text-slate-400 hover:bg-[#1E293B] hover:text-amber-400"
                        >
                          <Power className="h-3.5 w-3.5" />
                        </button>
                      </div>
                    </div>

                    <div className="mt-4">
                      <div className="text-[11px] text-slate-500">Saldo Atual</div>
                      <div
                        className={`tabular-nums mt-0.5 text-xl font-bold ${
                          c.saldoAtual < 0 ? 'text-red-400' : 'text-slate-100'
                        }`}
                      >
                        {formatCurrency(c.saldoAtual)}
                      </div>
                    </div>
                  </div>

                  <div className="mt-4 flex items-center justify-between border-t border-[#1E293B] pt-3 text-[11px] text-slate-500">
                    <span>Saldo inicial: {formatCurrency(c.saldoInicial)}</span>
                    <span>{c.permiteSaldoNegativo ? 'Permite negativo' : 'Bloqueia negativo'}</span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </section>
      )}

      {/* TAB: CARTÕES */}
      {tab === 'cartoes' && (
        <section className="space-y-4">
          <div className="flex items-center justify-between">
            <div>
              <h2 className="text-sm font-semibold text-slate-100">Cartões de Crédito</h2>
              <p className="text-xs text-slate-400">Controle limites, datas de fechamento e vencimento</p>
            </div>
            <button
              type="button"
              onClick={openNewCard}
              className="inline-flex items-center gap-1.5 rounded-xl bg-indigo-600 px-3.5 py-2 text-xs font-semibold text-white hover:bg-indigo-500"
            >
              <Plus className="h-4 w-4" />
              Novo Cartão
            </button>
          </div>

          {cartoes.length === 0 ? (
            <EmptyState
              icon={<CreditCard className="h-5 w-5" />}
              title="Nenhum cartão cadastrado"
              description="Adicione seus cartões de crédito para acompanhar limites utilizados e faturas."
              action={
                <button
                  type="button"
                  onClick={openNewCard}
                  className="rounded-xl bg-indigo-600 px-4 py-2 text-xs font-semibold text-white hover:bg-indigo-500"
                >
                  Cadastrar Cartão
                </button>
              }
            />
          ) : (
            <div className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-3">
              {cartoes.map((card) => {
                const usedPct =
                  card.limiteTotal > 0 ? (card.faturaAbertaTotal / card.limiteTotal) * 100 : 0;
                return (
                  <div
                    key={card.id}
                    className="rounded-xl border border-[#1E293B] bg-[#121824] p-5"
                  >
                    <div className="flex items-start justify-between">
                      <div>
                        <h3 className="text-sm font-semibold text-slate-100">{card.nome}</h3>
                        <p className="text-xs text-slate-400">
                          {card.instituicao || 'Cartão de Crédito'} • Fecha dia {card.diaFechamento} / Vence dia{' '}
                          {card.diaVencimento}
                        </p>
                      </div>
                      <button
                        type="button"
                        onClick={() => openEditCard(card)}
                        className="rounded-lg p-1.5 text-slate-400 hover:bg-[#1E293B] hover:text-slate-100"
                      >
                        <Pencil className="h-3.5 w-3.5" />
                      </button>
                    </div>
                    <div className="mt-4 grid grid-cols-2 gap-3 text-xs">
                      <div>
                        <div className="text-slate-500">Em aberto</div>
                        <div className="tabular-nums mt-0.5 text-base font-bold text-slate-100">
                          {formatCurrency(card.faturaAbertaTotal)}
                        </div>
                      </div>
                      <div className="text-right">
                        <div className="text-slate-500">Disponível</div>
                        <div className="tabular-nums mt-0.5 text-base font-bold text-emerald-400">
                          {formatCurrency(card.limiteDisponivel)}
                        </div>
                      </div>
                    </div>
                    <div className="mt-3 space-y-1">
                      <ProgressBar percent={usedPct} tone={usedPct > 85 ? 'red' : 'indigo'} />
                      <div className="text-right text-[11px] text-slate-500">
                        Limite total: {formatCurrency(card.limiteTotal)}
                      </div>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </section>
      )}

      {/* TAB: CATEGORIAS */}
      {tab === 'categorias' && (
        <section className="space-y-4">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div className="flex items-center gap-1 rounded-xl border border-[#1E293B] bg-[#121824] p-1">
              <button
                type="button"
                onClick={() => setCatFilter('DESPESA')}
                className={`rounded-lg px-3.5 py-1.5 text-xs font-medium transition-colors ${
                  catFilter === 'DESPESA' ? 'bg-[#1E293B] text-slate-100' : 'text-slate-400 hover:text-slate-200'
                }`}
              >
                Despesas
              </button>
              <button
                type="button"
                onClick={() => setCatFilter('ENTRADA')}
                className={`rounded-lg px-3.5 py-1.5 text-xs font-medium transition-colors ${
                  catFilter === 'ENTRADA' ? 'bg-[#1E293B] text-slate-100' : 'text-slate-400 hover:text-slate-200'
                }`}
              >
                Receitas
              </button>
            </div>
            <button
              type="button"
              onClick={openNewCategory}
              className="inline-flex items-center gap-1.5 rounded-xl bg-indigo-600 px-3.5 py-2 text-xs font-semibold text-white hover:bg-indigo-500"
            >
              <Plus className="h-4 w-4" />
              Nova Categoria
            </button>
          </div>

          <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-3">
            {filteredCategories.map((cat) => (
              <div
                key={cat.id}
                className={`flex items-center justify-between gap-3 rounded-xl border border-[#1E293B] bg-[#121824] px-4 py-3.5 ${
                  !cat.ativa ? 'opacity-55' : ''
                }`}
              >
                <div className="flex min-w-0 items-center gap-3">
                  <span
                    className="h-3.5 w-3.5 shrink-0 rounded-full"
                    style={{ backgroundColor: cat.cor || '#6366F1' }}
                  />
                  <div className="min-w-0">
                    <div className="truncate text-xs font-semibold text-slate-100">{cat.nome}</div>
                    <div className="text-[11px] text-slate-500">
                      {cat.limiteMensal
                        ? `Limite padrão: ${formatCurrency(cat.limiteMensal)}`
                        : cat.ativa
                          ? 'Ativa'
                          : 'Inativa'}
                    </div>
                  </div>
                </div>
                <div className="flex items-center gap-1">
                  <button
                    type="button"
                    onClick={() => openEditCategory(cat)}
                    title="Editar"
                    className="rounded-lg p-1.5 text-slate-400 hover:bg-[#1E293B] hover:text-slate-100"
                  >
                    <Pencil className="h-3.5 w-3.5" />
                  </button>
                  <button
                    type="button"
                    onClick={() => handleToggleCategory(cat)}
                    title={cat.ativa ? 'Desativar' : 'Reativar'}
                    className="rounded-lg p-1.5 text-slate-400 hover:bg-[#1E293B] hover:text-amber-400"
                  >
                    <Power className="h-3.5 w-3.5" />
                  </button>
                </div>
              </div>
            ))}
          </div>
        </section>
      )}

      {/* TAB: PERFIL */}
      {tab === 'perfil' && (
        <section className="max-w-xl rounded-xl border border-[#1E293B] bg-[#121824] p-6">
          <h2 className="text-sm font-semibold text-slate-100">Perfil do Titular Principal</h2>
          <p className="mt-0.5 text-xs text-slate-400">
            Sistema configurado no modo pessoal monousuário (moeda padrão: BRL)
          </p>

          <form onSubmit={handleSaveProfile} className="mt-5 space-y-4">
            <div className="grid grid-cols-1 gap-3.5 sm:grid-cols-2">
              <div>
                <label className="mb-1.5 block text-xs font-medium text-slate-400">Nome Completo</label>
                <input
                  type="text"
                  required
                  value={profNome}
                  onChange={(e) => setProfNome(e.target.value)}
                  className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
                />
              </div>
              <div>
                <label className="mb-1.5 block text-xs font-medium text-slate-400">Como prefere ser chamado</label>
                <input
                  type="text"
                  value={profApelido}
                  onChange={(e) => setProfApelido(e.target.value)}
                  className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
                />
              </div>
            </div>

            <div>
              <label className="mb-1.5 block text-xs font-medium text-slate-400">Telefone</label>
              <input
                type="text"
                value={profTel}
                onChange={(e) => setProfTel(e.target.value)}
                className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
              />
            </div>

            <div>
              <label className="mb-1.5 block text-xs font-medium text-slate-400">Observações</label>
              <textarea
                rows={3}
                value={profObs}
                onChange={(e) => setProfObs(e.target.value)}
                className="w-full resize-none rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
              />
            </div>

            <div className="flex justify-end border-t border-[#1E293B] pt-4">
              <button
                type="submit"
                disabled={savingProf}
                className="inline-flex items-center gap-2 rounded-xl bg-indigo-600 px-5 py-2 text-xs font-semibold text-white hover:bg-indigo-500 disabled:opacity-60"
              >
                {savingProf && <Loader2 className="h-3.5 w-3.5 animate-spin" />}
                Salvar Perfil
              </button>
            </div>
          </form>
        </section>
      )}

      {/* Modal: Account */}
      <Modal
        open={accOpen}
        onClose={() => setAccOpen(false)}
        title={editingAcc ? 'Editar Conta' : 'Nova Conta Financeira'}
        size="sm"
      >
        <form onSubmit={handleSaveAccount} className="space-y-4">
          <div>
            <label className="mb-1.5 block text-xs font-medium text-slate-400">Nome da Conta</label>
            <input
              type="text"
              required
              value={accNome}
              onChange={(e) => setAccNome(e.target.value)}
              placeholder="Ex: Nubank, Itaú Principal, Carteira"
              className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
            />
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="mb-1.5 block text-xs font-medium text-slate-400">Tipo</label>
              <select
                value={accTipo}
                onChange={(e) => setAccTipo(e.target.value)}
                className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
              >
                {ACCOUNT_TYPES.map((t) => (
                  <option key={t.value} value={t.value}>
                    {t.label}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="mb-1.5 block text-xs font-medium text-slate-400">Instituição</label>
              <input
                type="text"
                value={accInst}
                onChange={(e) => setAccInst(e.target.value)}
                placeholder="Ex: Nubank"
                className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
              />
            </div>
          </div>

          {!editingAcc && (
            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="mb-1.5 block text-xs font-medium text-slate-400">Saldo Inicial (R$)</label>
                <input
                  type="number"
                  step="0.01"
                  min="0"
                  required
                  value={accSaldo}
                  onChange={(e) => setAccSaldo(e.target.value)}
                  className="tabular-nums w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
                />
              </div>
              <div>
                <label className="mb-1.5 block text-xs font-medium text-slate-400">Data de Referência</label>
                <input
                  type="date"
                  required
                  value={accDataRef}
                  onChange={(e) => setAccDataRef(e.target.value)}
                  className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
                />
              </div>
            </div>
          )}

          <label className="flex cursor-pointer items-center gap-2.5 rounded-xl border border-[#1E293B] bg-[#0B0F19]/60 px-3.5 py-3 text-xs text-slate-300">
            <input
              type="checkbox"
              checked={accNegativo}
              onChange={(e) => setAccNegativo(e.target.checked)}
              className="h-4 w-4 accent-indigo-600"
            />
            Permitir saldo negativo (cheque especial / flexível)
          </label>

          <div className="flex justify-end gap-2.5 border-t border-[#1E293B] pt-4">
            <button
              type="button"
              onClick={() => setAccOpen(false)}
              className="rounded-xl border border-[#1E293B] bg-[#0B0F19] px-4 py-2 text-xs font-medium text-slate-300"
            >
              Cancelar
            </button>
            <button
              type="submit"
              disabled={savingAcc}
              className="inline-flex items-center gap-2 rounded-xl bg-indigo-600 px-5 py-2 text-xs font-semibold text-white hover:bg-indigo-500 disabled:opacity-60"
            >
              {savingAcc && <Loader2 className="h-3.5 w-3.5 animate-spin" />}
              Salvar Conta
            </button>
          </div>
        </form>
      </Modal>

      {/* Modal: Credit Card */}
      <Modal
        open={cardOpen}
        onClose={() => setCardOpen(false)}
        title={editingCard ? 'Editar Cartão' : 'Novo Cartão de Crédito'}
        size="sm"
      >
        <form onSubmit={handleSaveCard} className="space-y-4">
          <div>
            <label className="mb-1.5 block text-xs font-medium text-slate-400">Nome do Cartão</label>
            <input
              type="text"
              required
              value={cardNome}
              onChange={(e) => setCardNome(e.target.value)}
              placeholder="Ex: Ultravioleta, Black XP"
              className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
            />
          </div>
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="mb-1.5 block text-xs font-medium text-slate-400">Instituição</label>
              <input
                type="text"
                value={cardInst}
                onChange={(e) => setCardInst(e.target.value)}
                placeholder="Ex: Nubank"
                className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
              />
            </div>
            <div>
              <label className="mb-1.5 block text-xs font-medium text-slate-400">Limite Total (R$)</label>
              <input
                type="number"
                step="0.01"
                min="0.01"
                required
                value={cardLimite}
                onChange={(e) => setCardLimite(e.target.value)}
                className="tabular-nums w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
              />
            </div>
          </div>
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="mb-1.5 block text-xs font-medium text-slate-400">Dia de Fechamento (1-28)</label>
              <input
                type="number"
                min={1}
                max={28}
                required
                value={cardFech}
                onChange={(e) => setCardFech(e.target.value)}
                className="tabular-nums w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
              />
            </div>
            <div>
              <label className="mb-1.5 block text-xs font-medium text-slate-400">Dia de Vencimento (1-28)</label>
              <input
                type="number"
                min={1}
                max={28}
                required
                value={cardVenc}
                onChange={(e) => setCardVenc(e.target.value)}
                className="tabular-nums w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
              />
            </div>
          </div>
          <div className="flex justify-end gap-2.5 border-t border-[#1E293B] pt-4">
            <button
              type="button"
              onClick={() => setCardOpen(false)}
              className="rounded-xl border border-[#1E293B] bg-[#0B0F19] px-4 py-2 text-xs font-medium text-slate-300"
            >
              Cancelar
            </button>
            <button
              type="submit"
              disabled={savingCard}
              className="inline-flex items-center gap-2 rounded-xl bg-indigo-600 px-5 py-2 text-xs font-semibold text-white hover:bg-indigo-500 disabled:opacity-60"
            >
              {savingCard && <Loader2 className="h-3.5 w-3.5 animate-spin" />}
              Salvar Cartão
            </button>
          </div>
        </form>
      </Modal>

      {/* Modal: Category */}
      <Modal
        open={catOpen}
        onClose={() => setCatOpen(false)}
        title={editingCat ? 'Editar Categoria' : 'Nova Categoria'}
        size="sm"
      >
        <form onSubmit={handleSaveCategory} className="space-y-4">
          <div>
            <label className="mb-1.5 block text-xs font-medium text-slate-400">Nome</label>
            <input
              type="text"
              required
              value={catNome}
              onChange={(e) => setCatNome(e.target.value)}
              placeholder="Ex: Streaming, Investimentos"
              className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
            />
          </div>

          {!editingCat && (
            <div>
              <label className="mb-1.5 block text-xs font-medium text-slate-400">Tipo</label>
              <select
                value={catTipo}
                onChange={(e) => setCatTipo(e.target.value as TipoCategoria)}
                className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
              >
                <option value="DESPESA">Despesa</option>
                <option value="ENTRADA">Receita</option>
              </select>
            </div>
          )}

          <div>
            <label className="mb-2 block text-xs font-medium text-slate-400">Cor de Destaque</label>
            <div className="flex flex-wrap gap-2">
              {CATEGORY_COLOR_SWATCHES.map((swatch) => (
                <button
                  key={swatch}
                  type="button"
                  onClick={() => setCatCor(swatch)}
                  className="flex h-7 w-7 items-center justify-center rounded-full border border-white/15 transition-transform hover:scale-110"
                  style={{ backgroundColor: swatch }}
                >
                  {catCor === swatch && <Check className="h-3.5 w-3.5 text-white drop-shadow" />}
                </button>
              ))}
            </div>
          </div>

          {catTipo === 'DESPESA' && (
            <div>
              <label className="mb-1.5 block text-xs font-medium text-slate-400">
                Limite Mensal Padrão (R$, opcional)
              </label>
              <input
                type="number"
                step="0.01"
                min="0"
                value={catLimite}
                onChange={(e) => setCatLimite(e.target.value)}
                placeholder="Ex: 600,00"
                className="tabular-nums w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
              />
            </div>
          )}

          <div className="flex justify-end gap-2.5 border-t border-[#1E293B] pt-4">
            <button
              type="button"
              onClick={() => setCatOpen(false)}
              className="rounded-xl border border-[#1E293B] bg-[#0B0F19] px-4 py-2 text-xs font-medium text-slate-300"
            >
              Cancelar
            </button>
            <button
              type="submit"
              disabled={savingCat}
              className="inline-flex items-center gap-2 rounded-xl bg-indigo-600 px-5 py-2 text-xs font-semibold text-white hover:bg-indigo-500 disabled:opacity-60"
            >
              {savingCat && <Loader2 className="h-3.5 w-3.5 animate-spin" />}
              Salvar Categoria
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
