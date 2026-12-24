import type { YearMonthState } from '../types/finance';

const brlFormatter = new Intl.NumberFormat('pt-BR', {
  style: 'currency',
  currency: 'BRL',
  minimumFractionDigits: 2,
  maximumFractionDigits: 2,
});

const compactFormatter = new Intl.NumberFormat('pt-BR', {
  style: 'currency',
  currency: 'BRL',
  notation: 'compact',
  maximumFractionDigits: 1,
});

const MONTHS_PT = [
  'Janeiro',
  'Fevereiro',
  'Março',
  'Abril',
  'Maio',
  'Junho',
  'Julho',
  'Agosto',
  'Setembro',
  'Outubro',
  'Novembro',
  'Dezembro',
];

export function formatCurrency(value: number | null | undefined): string {
  return brlFormatter.format(value ?? 0);
}

export function formatCompactCurrency(value: number): string {
  return compactFormatter.format(value);
}

export function formatPercent(value: number): string {
  return `${value.toFixed(1).replace('.', ',')}%`;
}

export function formatDate(isoDate: string | null | undefined): string {
  if (!isoDate) return '—';
  const [y, m, d] = isoDate.split('-');
  if (!y || !m || !d) return isoDate;
  return `${d}/${m}/${y}`;
}

export function formatMonthYear(ano: number, mes: number): string {
  const name = MONTHS_PT[Math.max(0, Math.min(11, mes - 1))];
  return `${name} ${ano}`;
}

export function todayIso(): string {
  const now = new Date();
  const y = now.getFullYear();
  const m = String(now.getMonth() + 1).padStart(2, '0');
  const d = String(now.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

export function currentYearMonth(): YearMonthState {
  const now = new Date();
  return { ano: now.getFullYear(), mes: now.getMonth() + 1 };
}

export function shiftYearMonth(ym: YearMonthState, deltaMonths: number): YearMonthState {
  const d = new Date(ym.ano, ym.mes - 1 + deltaMonths, 1);
  return { ano: d.getFullYear(), mes: d.getMonth() + 1 };
}

export function monthBounds(ano: number, mes: number): { inicio: string; fim: string } {
  const lastDay = new Date(ano, mes, 0).getDate();
  const mm = String(mes).padStart(2, '0');
  const dd = String(lastDay).padStart(2, '0');
  return {
    inicio: `${ano}-${mm}-01`,
    fim: `${ano}-${mm}-${dd}`,
  };
}

export const ACCOUNT_TYPES: { value: string; label: string }[] = [
  { value: 'CORRENTE', label: 'Conta Corrente' },
  { value: 'DIGITAL', label: 'Conta Digital' },
  { value: 'POUPANCA', label: 'Poupança' },
  { value: 'DINHEIRO', label: 'Carteira / Dinheiro' },
  { value: 'INVESTIMENTO', label: 'Corretora / Investimento' },
  { value: 'OUTRA', label: 'Outra' },
];

export const PAYMENT_METHODS: { value: string; label: string }[] = [
  { value: 'PIX', label: 'PIX' },
  { value: 'DEBITO', label: 'Cartão de Débito' },
  { value: 'CREDITO', label: 'Cartão de Crédito' },
  { value: 'TRANSFERENCIA', label: 'Transferência' },
  { value: 'BOLETO', label: 'Boleto' },
  { value: 'DINHEIRO', label: 'Dinheiro' },
];

export const CATEGORY_COLOR_SWATCHES = [
  '#10B981',
  '#14B8A6',
  '#38BDF8',
  '#3B82F6',
  '#6366F1',
  '#8B5CF6',
  '#A855F7',
  '#EC4899',
  '#F43F5E',
  '#EF4444',
  '#FB923C',
  '#F59E0B',
  '#84CC16',
  '#64748B',
];

export function accountTypeLabel(tipo: string): string {
  return ACCOUNT_TYPES.find((t) => t.value === tipo)?.label ?? tipo;
}
