import type {
  ApiErrorPayload,
  CartaoCredito,
  CartaoPayload,
  Categoria,
  CategoriaCreatePayload,
  CategoriaUpdatePayload,
  ContaCreatePayload,
  ContaFinanceira,
  ContaUpdatePayload,
  DashboardResumo,
  EvolucaoMensalItem,
  FaturaCartao,
  Movimentacao,
  MovimentacaoCreatePayload,
  MovimentacaoFiltros,
  MovimentacaoReservaPayload,
  MovimentacaoUpdatePayload,
  OrcamentoCategoriaItem,
  OrcamentoMensalResumo,
  OrcamentoPayload,
  Perfil,
  PerfilUpdatePayload,
  RelatorioGerado,
  ReservaCreatePayload,
  ReservaFinanceira,
  ReservaUpdatePayload,
  TipoCategoria,
  Transferencia,
  TransferenciaPayload,
} from '../types/finance';

const API_BASE = (import.meta.env.VITE_API_URL as string | undefined)?.replace(/\/$/, '') ?? '';
const AUTH_STORAGE_KEY = 'finledger_auth_token';

export class ApiError extends Error {
  status: number;
  fieldErrors: { field: string; message: string }[];

  constructor(status: number, message: string, fieldErrors: { field: string; message: string }[] = []) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

export function encodeBasicAuth(username: string, password: string): string {
  const bytes = new TextEncoder().encode(`${username}:${password}`);
  let binary = '';
  bytes.forEach((b) => {
    binary += String.fromCharCode(b);
  });
  return btoa(binary);
}

export function getStoredAuthToken(): string | null {
  return localStorage.getItem(AUTH_STORAGE_KEY);
}

export function setStoredAuthToken(token: string | null): void {
  if (token) {
    localStorage.setItem(AUTH_STORAGE_KEY, token);
  } else {
    localStorage.removeItem(AUTH_STORAGE_KEY);
  }
}

let onUnauthorizedCallback: (() => void) | null = null;
export function setUnauthorizedHandler(handler: (() => void) | null): void {
  onUnauthorizedCallback = handler;
}

async function request<T>(
  path: string,
  options: RequestInit = {},
  overrideToken?: string
): Promise<T> {
  const token = overrideToken ?? getStoredAuthToken();
  const headers = new Headers(options.headers);
  headers.set('Accept', 'application/json');
  headers.set('X-Requested-With', 'XMLHttpRequest');
  if (options.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }
  if (token) {
    headers.set('Authorization', `Basic ${token}`);
  }

  let res: Response;
  try {
    res = await fetch(`${API_BASE}${path}`, { ...options, headers });
  } catch {
    throw new ApiError(0, 'Não foi possível conectar à API. Verifique se o back-end está em execução.');
  }

  if (res.status === 204) {
    return undefined as T;
  }

  const contentType = res.headers.get('content-type') ?? '';
  const isJson = contentType.includes('application/json');

  if (!res.ok) {
    let payload: ApiErrorPayload | null = null;
    if (isJson) {
      try {
        payload = (await res.json()) as ApiErrorPayload;
      } catch {
        payload = null;
      }
    }
    if (res.status === 401 && !overrideToken && onUnauthorizedCallback) {
      onUnauthorizedCallback();
    }
    const msg =
      payload?.fieldErrors && payload.fieldErrors.length > 0
        ? payload.fieldErrors.map((f) => `${f.field}: ${f.message}`).join(' • ')
        : payload?.message || `Erro na requisição (${res.status}).`;
    throw new ApiError(res.status, msg, payload?.fieldErrors ?? []);
  }

  if (isJson) {
    return (await res.json()) as T;
  }
  return (await res.text()) as unknown as T;
}

function buildQuery(params: Record<string, string | number | boolean | undefined | null>): string {
  const qs = new URLSearchParams();
  Object.entries(params).forEach(([k, v]) => {
    if (v !== undefined && v !== null && v !== '') {
      qs.set(k, String(v));
    }
  });
  const str = qs.toString();
  return str ? `?${str}` : '';
}

export const api = {
  auth: {
    me: (overrideToken?: string) => request<Perfil>('/api/auth/me', {}, overrideToken),
    getPerfil: () => request<Perfil>('/api/perfil'),
    updatePerfil: (payload: PerfilUpdatePayload) =>
      request<Perfil>('/api/perfil', { method: 'PUT', body: JSON.stringify(payload) }),
  },

  dashboard: {
    resumo: (ano: number, mes: number, porCaixa = false) =>
      request<DashboardResumo>(`/api/dashboard/resumo${buildQuery({ ano, mes, porCaixa })}`),
    evolucao: (meses = 6, ano?: number, mes?: number, porCaixa = false) =>
      request<EvolucaoMensalItem[]>(`/api/dashboard/evolucao${buildQuery({ meses, ano, mes, porCaixa })}`),
  },

  movimentacoes: {
    listar: (filtros: MovimentacaoFiltros = {}) =>
      request<Movimentacao[]>(
        `/api/movimentacoes${buildQuery({
          tipo: filtros.tipo,
          categoriaId: filtros.categoriaId,
          contaId: filtros.contaId,
          status: filtros.status,
          busca: filtros.busca,
          inicio: filtros.inicio,
          fim: filtros.fim,
        })}`
      ),
    criar: (payload: MovimentacaoCreatePayload) =>
      request<Movimentacao>('/api/movimentacoes', { method: 'POST', body: JSON.stringify(payload) }),
    atualizar: (id: string, payload: MovimentacaoUpdatePayload) =>
      request<Movimentacao>(`/api/movimentacoes/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
    efetivar: (id: string, dataPagamento?: string) =>
      request<Movimentacao>(`/api/movimentacoes/${id}/efetivar${buildQuery({ dataPagamento })}`, {
        method: 'PATCH',
      }),
    cancelar: (id: string, justificativa?: string) =>
      request<Movimentacao>(`/api/movimentacoes/${id}/cancelar${buildQuery({ justificativa })}`, {
        method: 'POST',
      }),
  },

  contas: {
    listar: () => request<ContaFinanceira[]>('/api/contas'),
    criar: (payload: ContaCreatePayload) =>
      request<ContaFinanceira>('/api/contas', { method: 'POST', body: JSON.stringify(payload) }),
    atualizar: (id: string, payload: ContaUpdatePayload) =>
      request<ContaFinanceira>(`/api/contas/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
    desativar: (id: string) => request<void>(`/api/contas/${id}/desativar`, { method: 'PATCH' }),
    reativar: (id: string) => request<void>(`/api/contas/${id}/reativar`, { method: 'PATCH' }),
  },

  transferencias: {
    listar: (contaId?: string) => request<Transferencia[]>(`/api/transferencias${buildQuery({ contaId })}`),
    criar: (payload: TransferenciaPayload) =>
      request<Transferencia>('/api/transferencias', { method: 'POST', body: JSON.stringify(payload) }),
  },

  cartoes: {
    listar: () => request<CartaoCredito[]>('/api/cartoes'),
    criar: (payload: CartaoPayload) =>
      request<CartaoCredito>('/api/cartoes', { method: 'POST', body: JSON.stringify(payload) }),
    atualizar: (id: string, payload: CartaoPayload) =>
      request<CartaoCredito>(`/api/cartoes/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
    faturas: (id: string, abertas = false) =>
      request<FaturaCartao[]>(`/api/cartoes/${id}/faturas${buildQuery({ abertas })}`),
    pagarFatura: (faturaId: string, payload: { contaId: string; valor: number; data: string; observacao?: string }) =>
      request<unknown>(`/api/cartoes/faturas/${faturaId}/pagamentos`, {
        method: 'POST',
        body: JSON.stringify(payload),
      }),
  },

  categorias: {
    listar: (tipo?: TipoCategoria, apenasAtivas = false) =>
      request<Categoria[]>(`/api/categorias${buildQuery({ tipo, apenasAtivas })}`),
    criar: (payload: CategoriaCreatePayload) =>
      request<Categoria>('/api/categorias', { method: 'POST', body: JSON.stringify(payload) }),
    atualizar: (id: string, payload: CategoriaUpdatePayload) =>
      request<Categoria>(`/api/categorias/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
    desativar: (id: string) => request<void>(`/api/categorias/${id}/desativar`, { method: 'PATCH' }),
    reativar: (id: string) => request<void>(`/api/categorias/${id}/reativar`, { method: 'PATCH' }),
  },

  orcamentos: {
    resumo: (ano: number, mes: number) =>
      request<OrcamentoMensalResumo>(`/api/orcamentos${buildQuery({ ano, mes })}`),
    definir: (payload: OrcamentoPayload) =>
      request<OrcamentoCategoriaItem>('/api/orcamentos', { method: 'PUT', body: JSON.stringify(payload) }),
    remover: (id: string) => request<void>(`/api/orcamentos/${id}`, { method: 'DELETE' }),
  },

  reservas: {
    listar: () => request<ReservaFinanceira[]>('/api/reservas'),
    criar: (payload: ReservaCreatePayload) =>
      request<ReservaFinanceira>('/api/reservas', { method: 'POST', body: JSON.stringify(payload) }),
    atualizar: (id: string, payload: ReservaUpdatePayload) =>
      request<ReservaFinanceira>(`/api/reservas/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
    desativar: (id: string) => request<void>(`/api/reservas/${id}/desativar`, { method: 'PATCH' }),
    depositar: (id: string, payload: MovimentacaoReservaPayload) =>
      request<void>(`/api/reservas/${id}/depositos`, { method: 'POST', body: JSON.stringify(payload) }),
    retirar: (id: string, payload: MovimentacaoReservaPayload) =>
      request<void>(`/api/reservas/${id}/retiradas`, { method: 'POST', body: JSON.stringify(payload) }),
  },

  relatorios: {
    gerarMovimentacoes: (payload: { inicio: string; fim: string; porCaixa: boolean; formato: 'PDF' | 'EXCEL' }) =>
      request<RelatorioGerado>('/api/relatorios/movimentacoes', {
        method: 'POST',
        body: JSON.stringify(payload),
      }),
    baixarArquivo: async (downloadUrl: string, filename: string) => {
      const token = getStoredAuthToken();
      const res = await fetch(`${API_BASE}${downloadUrl}`, {
        headers: {
          'X-Requested-With': 'XMLHttpRequest',
          ...(token ? { Authorization: `Basic ${token}` } : {}),
        },
      });
      if (!res.ok) throw new ApiError(res.status, 'Não foi possível baixar o relatório.');
      const blob = await res.blob();
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = filename;
      document.body.appendChild(a);
      a.click();
      a.remove();
      URL.revokeObjectURL(url);
    },
  },
};
