import { useEffect, useState, type FormEvent } from 'react';
import { ArrowRight, Loader2 } from 'lucide-react';
import { api } from '../../lib/api';
import { formatCurrency, todayIso } from '../../lib/format';
import { useToast } from '../../contexts/ToastContext';
import { Modal } from '../ui/Modal';
import type { ContaFinanceira } from '../../types/finance';

interface TransferModalProps {
  open: boolean;
  onClose: () => void;
  contas: ContaFinanceira[];
  onSaved: () => void;
}

export function TransferModal({ open, onClose, contas, onSaved }: TransferModalProps) {
  const toast = useToast();
  const ativas = contas.filter((c) => c.ativa);
  const [origemId, setOrigemId] = useState('');
  const [destinoId, setDestinoId] = useState('');
  const [valor, setValor] = useState('');
  const [data, setData] = useState(todayIso());
  const [observacao, setObservacao] = useState('');
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (!open) return;
    setOrigemId(ativas[0]?.id ?? '');
    setDestinoId(ativas[1]?.id ?? '');
    setValor('');
    setData(todayIso());
    setObservacao('');
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [open]);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    const num = Number(valor.replace(',', '.'));
    if (!origemId || !destinoId || origemId === destinoId) {
      toast.error('Selecione contas de origem e destino diferentes.');
      return;
    }
    if (!Number.isFinite(num) || num <= 0) {
      toast.error('Informe um valor válido.');
      return;
    }
    setSaving(true);
    try {
      await api.transferencias.criar({
        contaOrigemId: origemId,
        contaDestinoId: destinoId,
        valor: Number(num.toFixed(2)),
        data,
        observacao: observacao.trim() || null,
      });
      toast.success('Transferência efetuada com sucesso.');
      onSaved();
      onClose();
    } catch (err) {
      toast.error(err instanceof Error ? err.message : 'Erro ao transferir.');
    } finally {
      setSaving(false);
    }
  };

  return (
    <Modal
      open={open}
      onClose={onClose}
      title="Transferência entre Contas"
      subtitle="Movimente saldo entre suas contas sem afetar receitas ou despesas"
      size="sm"
    >
      {ativas.length < 2 ? (
        <p className="text-sm text-slate-400">
          Cadastre pelo menos duas contas ativas em <strong className="text-slate-200">Contas &amp; Ajustes</strong>{' '}
          para realizar transferências.
        </p>
      ) : (
        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="space-y-3">
            <div>
              <label className="mb-1.5 block text-xs font-medium text-slate-400">Conta de Origem</label>
              <select
                value={origemId}
                onChange={(e) => setOrigemId(e.target.value)}
                className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
              >
                {ativas.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.nome} — {formatCurrency(c.saldoAtual)}
                  </option>
                ))}
              </select>
            </div>

            <div className="flex justify-center">
              <div className="flex h-7 w-7 items-center justify-center rounded-full border border-[#1E293B] bg-[#0B0F19] text-indigo-400">
                <ArrowRight className="h-3.5 w-3.5 rotate-90" />
              </div>
            </div>

            <div>
              <label className="mb-1.5 block text-xs font-medium text-slate-400">Conta de Destino</label>
              <select
                value={destinoId}
                onChange={(e) => setDestinoId(e.target.value)}
                className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
              >
                {ativas.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.nome} — {formatCurrency(c.saldoAtual)}
                  </option>
                ))}
              </select>
            </div>
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="mb-1.5 block text-xs font-medium text-slate-400">Valor (R$)</label>
              <input
                type="number"
                step="0.01"
                min="0.01"
                required
                value={valor}
                onChange={(e) => setValor(e.target.value)}
                placeholder="0,00"
                className="tabular-nums w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3 py-2.5 text-sm font-semibold text-slate-100 focus:border-indigo-500 focus:outline-none"
              />
            </div>
            <div>
              <label className="mb-1.5 block text-xs font-medium text-slate-400">Data</label>
              <input
                type="date"
                required
                value={data}
                onChange={(e) => setData(e.target.value)}
                className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3 py-2.5 text-sm text-slate-100 focus:border-indigo-500 focus:outline-none"
              />
            </div>
          </div>

          <div>
            <label className="mb-1.5 block text-xs font-medium text-slate-400">Observação (opcional)</label>
            <input
              type="text"
              value={observacao}
              onChange={(e) => setObservacao(e.target.value)}
              placeholder="Ex: Reserva para investimentos"
              className="w-full rounded-xl border border-[#1E293B] bg-[#0B0F19] px-3 py-2.5 text-sm text-slate-100 placeholder-slate-600 focus:border-indigo-500 focus:outline-none"
            />
          </div>

          <div className="flex justify-end gap-2.5 border-t border-[#1E293B] pt-4">
            <button
              type="button"
              onClick={onClose}
              className="rounded-xl border border-[#1E293B] bg-[#0B0F19] px-4 py-2 text-xs font-medium text-slate-300 hover:text-white"
            >
              Cancelar
            </button>
            <button
              type="submit"
              disabled={saving}
              className="inline-flex items-center gap-2 rounded-xl bg-indigo-600 px-5 py-2 text-xs font-semibold text-white hover:bg-indigo-500 disabled:opacity-60"
            >
              {saving && <Loader2 className="h-3.5 w-3.5 animate-spin" />}
              Confirmar Transferência
            </button>
          </div>
        </form>
      )}
    </Modal>
  );
}
