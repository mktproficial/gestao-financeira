import { useEffect, useState, type FormEvent } from 'react';
import { ArrowDownLeft, ArrowUpRight, Loader2 } from 'lucide-react';
import { api } from '../../lib/api';
import { formatCurrency, PAYMENT_METHODS, todayIso } from '../../lib/format';
import { useToast } from '../../contexts/ToastContext';
import { Modal } from '../ui/Modal';
import type {
  Categoria,
  ContaFinanceira,
  Movimentacao,
  StatusMovimentacao,
  TipoMovimentacao,
} from '../../types/finance';

interface TransactionModalProps {
  open: boolean;
  onClose: () => void;
  editing: Movimentacao | null;
  contas: ContaFinanceira[];
  categorias: Categoria[];
  onSaved: () => void;
}

export function TransactionModal({
  open,
  onClose,
  editing,
  contas,
  categorias,
  onSaved,
}: TransactionModalProps) {
  const toast = useToast();
  const [tipo, setTipo] = useState<TipoMovimentacao>('DESPESA');
  const [descricao, setDescricao] = useState('');
  const [valor, setValor] = useState('');
  const [dataCompetencia, setDataCompetencia] = useState(todayIso());
  const [dataPagamento, setDataPagamento] = useState(todayIso());
  const [categoriaId, setCategoriaId] = useState('');
  const [contaId, setContaId] = useState('');
  const [formaPagamento, setFormaPagamento] = useState('PIX');
  const [status, setStatus] = useState<StatusMovimentacao>('EFETIVADA');
  const [observacoes, setObservacoes] = useState('');
  const [saving, setSaving] = useState(false);

  const contasAtivas = contas.filter((c) => c.ativa || c.id === editing?.contaId);
  const categoriasFiltradas = categorias.filter(
    (c) => c.tipo === tipo && (c.ativa || c.id === editing?.categoriaId)
  );

  useEffect(() => {
    if (!open) return;
    if (editing) {
      setTipo(editing.tipo);
      setDescricao(editing.descricao);
      setValor(String(editing.valor));
      setDataCompetencia(editing.dataCompetencia);
      setDataPagamento(editing.dataPagamentoRecebimento ?? editing.dataCaixa ?? editing.dataCompetencia);
      setCategoriaId(editing.categoriaId ?? '');
      setContaId(editing.contaId ?? '');
      setFormaPagamento(editing.formaPagamento ?? 'PIX');
      setStatus(editing.status === 'CANCELADA' ? 'EFETIVADA' : editing.status);
      setObservacoes(editing.observacoes ?? '');
    } else {
      setTipo('DESPESA');
      setDescricao('');
      setValor('');
      const today = todayIso();
      setDataCompetencia(today);
      setDataPagamento(today);
      setCategoriaId('');
      setContaId(contasAtivas[0]?.id ?? '');
      setFormaPagamento('PIX');
      setStatus('EFETIVADA');
      setObservacoes('');
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [open, editing]);

  const handleTipoChange = (novoTipo: TipoMovimentacao) => {
    setTipo(novoTipo);
    const catStillValid = categorias.some((c) => c.id === categoriaId && c.tipo === novoTipo);
    if (!catStillValid) setCategoriaId('');
  };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    const numericValue = Number(valor.replace(',', '.'));
    if (!descricao.trim()) {
      toast.error('Informe uma descrição para a transação.');
      return;
    }
    if (!Number.isFinite(numericValue) || numericValue <= 0) {
      toast.error('Informe um valor maior que zero.');
      return;
    }

    setSaving(true);
    try {
      const payload = {
        tipo,
        descricao: descricao.trim(),
        valor: Number(numericValue.toFixed(2)),
        dataCompetencia,
        dataPagamentoRecebimento: status === 'EFETIVADA' ? dataPagamento || dataCompetencia : null,
        categoriaId: categoriaId || null,
        contaId: contaId || null,
        formaPagamento: formaPagamento || null,
        observacoes: observacoes.trim() || null,
        status,
      };
      if (editing) {
        await api.movimentacoes.atualizar(editing.id, payload);
        toast.success('Transação atualizada com sucesso.');
      } else {
        await api.movimentacoes.criar(payload);
        toast.success(tipo === 'ENTRADA' ? 'Receita registrada com sucesso.' : 'Despesa registrada com sucesso.');
      }
      onSaved();
      onClose();
    } catch (err) {
      toast.error(err instanceof Error ? err.message : 'Erro ao salvar transação.');
    } finally {
      setSaving(false);
    }
  };

  return (
    <Modal
      open={open}
      onClose={onClose}
      title={editing ? 'Editar Transação' : 'Nova Transação'}
      subtitle={editing ? 'Atualize os dados do lançamento' : 'Registre uma receita ou despesa rapidamente'}
    >
      <form onSubmit={handleSubmit} className="space-y-4">
        {/* Segmented Type Selector */}
        <div className="grid grid-cols-2 gap-2 rounded-xl border border-[#1E293B] bg-[#0B0F19] p-1">
          <button
            type="button"
            onClick={() => handleTipoChange('DESPESA')}
            className={`flex items-center justify-center gap-2 rounded-lg py-2 text-xs font-semibold transition-all ${
              tipo === 'DESPESA'
                ? 'border border-red-500/30 bg-red-500/15 text-red-400'
                : 'text-slate-400 hover:text-slate-200'
            }`}
          >
            <ArrowDownLeft className="h-3.5 w-3.5" />
            Despesa
          </button>
          <button
            type="button"
            onClick={() => handleTipoChange('ENTRADA')}
            className={`flex items-center justify-center gap-2 rounded-lg py-2 text-xs font-semibold transition-all ${
              tipo === 'ENTRADA'
                ? 'border border-emerald-500/30 bg-emerald-500/15 text-emerald-400'
                : 'text-slate-400 hover:text-slate-200'
            }`}
          >
            <ArrowUpRight className="h-3.5 w-3.5" />
            Receita
          </button>
        </div>

        {/* Amount + Description */}
        <div className="grid grid-cols-1 gap-3.5 sm:grid-cols-12">
          <div className="sm:col-span-5">
            <label className="mb-1.5 block text-xs font-medium text-slate-400">Valor (R$)</label>
            <input
              type="number"
              step="0.01"
              min="0.01"
              required
              autoFocus
              value={valor}
              onChange={(e) => setValor(e.target.value)}
              placeholder="0,00"
              className="tabular-nums w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-base font-semibold text-slate-100 placeholder-slate-600 focus:border-indigo-500 focus:outline-none"
            />
          </div>
          <div className="sm:col-span-7">
            <label className="mb-1.5 block text-xs font-medium text-slate-400">Descrição</label>
            <input
              type="text"
              required
              maxLength={200}
              value={descricao}
              onChange={(e) => setDescricao(e.target.value)}
              placeholder={tipo === 'DESPESA' ? 'Ex: Supermercado, Aluguel...' : 'Ex: Salário, Freela...'}
              className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2.5 text-sm text-slate-100 placeholder-slate-600 focus:border-indigo-500 focus:outline-none"
            />
          </div>
        </div>

        {/* Category + Account */}
        <div className="grid grid-cols-1 gap-3.5 sm:grid-cols-2">
          <div>
            <label className="mb-1.5 block text-xs font-medium text-slate-400">Categoria</label>
            <select
              value={categoriaId}
              onChange={(e) => setCategoriaId(e.target.value)}
              className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
            >
              <option value="">Sem categoria</option>
              {categoriasFiltradas.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.nome}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="mb-1.5 block text-xs font-medium text-slate-400">Conta / Carteira</label>
            <select
              value={contaId}
              onChange={(e) => setContaId(e.target.value)}
              className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
            >
              <option value="">Sem conta vinculada</option>
              {contasAtivas.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.nome} ({formatCurrency(c.saldoAtual)})
                </option>
              ))}
            </select>
          </div>
        </div>

        {/* Dates + Payment method + Status */}
        <div className="grid grid-cols-1 gap-3.5 sm:grid-cols-2">
          <div>
            <label className="mb-1.5 block text-xs font-medium text-slate-400">Data de Competência</label>
            <input
              type="date"
              required
              value={dataCompetencia}
              onChange={(e) => setDataCompetencia(e.target.value)}
              className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
            />
          </div>

          <div>
            <label className="mb-1.5 block text-xs font-medium text-slate-400">Forma de Pagamento</label>
            <select
              value={formaPagamento}
              onChange={(e) => setFormaPagamento(e.target.value)}
              className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
            >
              {PAYMENT_METHODS.map((pm) => (
                <option key={pm.value} value={pm.value}>
                  {pm.label}
                </option>
              ))}
            </select>
          </div>
        </div>

        <div className="grid grid-cols-1 gap-3.5 sm:grid-cols-2">
          <div>
            <label className="mb-1.5 block text-xs font-medium text-slate-400">Status</label>
            <select
              value={status}
              onChange={(e) => setStatus(e.target.value as StatusMovimentacao)}
              className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
            >
              <option value="EFETIVADA">Efetivada (consolidada no saldo)</option>
              <option value="PENDENTE">Pendente (prevista)</option>
            </select>
          </div>

          {status === 'EFETIVADA' && (
            <div>
              <label className="mb-1.5 block text-xs font-medium text-slate-400">Data de Caixa / Pagamento</label>
              <input
                type="date"
                value={dataPagamento}
                onChange={(e) => setDataPagamento(e.target.value)}
                className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
              />
            </div>
          )}
        </div>

        <div>
          <label className="mb-1.5 block text-xs font-medium text-slate-400">Observações (opcional)</label>
          <textarea
            rows={2}
            value={observacoes}
            onChange={(e) => setObservacoes(e.target.value)}
            placeholder="Detalhes adicionais..."
            className="w-full resize-none rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3.5 py-2 text-sm text-slate-100 placeholder-slate-600 focus:border-indigo-500 focus:outline-none"
          />
        </div>

        <div className="flex items-center justify-end gap-2.5 border-t border-[#1E293B] pt-4">
          <button
            type="button"
            onClick={onClose}
            className="rounded-xl border border-[#1E293B] bg-[#0B0F19] px-4 py-2 text-xs font-medium text-slate-300 transition-colors hover:text-white"
          >
            Cancelar
          </button>
          <button
            type="submit"
            disabled={saving}
            className={`inline-flex items-center gap-2 rounded-xl px-5 py-2 text-xs font-semibold text-white transition-colors disabled:opacity-60 ${
              tipo === 'ENTRADA'
                ? 'bg-emerald-600 hover:bg-emerald-500'
                : 'bg-indigo-600 hover:bg-indigo-500'
            }`}
          >
            {saving && <Loader2 className="h-3.5 w-3.5 animate-spin" />}
            {editing ? 'Salvar Alterações' : 'Registrar Transação'}
          </button>
        </div>
      </form>
    </Modal>
  );
}
