export type TipoMovimentacao = 'ENTRADA' | 'DESPESA';
export type StatusMovimentacao = 'PENDENTE' | 'EFETIVADA' | 'CANCELADA';
export type TipoCategoria = 'ENTRADA' | 'DESPESA';

export interface ApiErrorPayload {
  timestamp?: string;
  status: number;
  error?: string;
  message: string;
  path?: string;
  fieldErrors?: { field: string; message: string }[];
}

export interface Perfil {
  username: string;
  pessoaId: string;
  nome: string;
  apelido: string | null;
  telefone: string | null;
  observacoes: string | null;
  moeda: string;
}

export interface PerfilUpdatePayload {
  nome: string;
  apelido?: string | null;
  telefone?: string | null;
  observacoes?: string | null;
}

export interface Categoria {
  id: string;
  nome: string;
  tipo: TipoCategoria;
  parentId: string | null;
  ativa: boolean;
  padrao: boolean;
  cor: string | null;
  limiteMensal: number | null;
}

export interface CategoriaCreatePayload {
  nome: string;
  tipo: TipoCategoria;
  parentId?: string | null;
  cor?: string | null;
  limiteMensal?: number | null;
}

export interface CategoriaUpdatePayload {
  nome: string;
  cor?: string | null;
  limiteMensal?: number | null;
}

export interface ContaFinanceira {
  id: string;
  nome: string;
  tipo: string;
  instituicao: string | null;
  proprietario: string;
  proprietarioTipo: string;
  saldoInicial: number;
  saldoAtual: number;
  dataReferenciaSaldo: string;
  ativa: boolean;
  permiteSaldoNegativo: boolean;
}

export interface ContaCreatePayload {
  nome: string;
  tipo: string;
  instituicao?: string | null;
  saldoInicial: number;
  dataReferenciaSaldo: string;
  permiteSaldoNegativo: boolean;
}

export interface ContaUpdatePayload {
  nome: string;
  tipo: string;
  instituicao?: string | null;
  permiteSaldoNegativo: boolean;
}

export interface CartaoCredito {
  id: string;
  nome: string;
  instituicao: string | null;
  titularNome: string;
  limiteTotal: number;
  limiteDisponivel: number;
  faturaAbertaTotal: number;
  diaFechamento: number;
  diaVencimento: number;
  ativo: boolean;
}

export interface CartaoPayload {
  nome: string;
  instituicao?: string | null;
  limiteTotal: number;
  diaFechamento: number;
  diaVencimento: number;
  ativo?: boolean;
}

export interface FaturaCartao {
  id: string;
  cartaoId: string;
  competenciaAno: number;
  competenciaMes: number;
  dataFechamento: string;
  dataVencimento: string;
  valorTotal: number;
  valorPago: number;
  saldoAberto: number;
  status: 'ABERTA' | 'FECHADA' | 'PAGA' | 'PARCIAL';
}

export interface Movimentacao {
  id: string;
  dataCompetencia: string;
  dataCaixa: string | null;
  dataPagamentoRecebimento: string | null;
  tipo: TipoMovimentacao;
  descricao: string;
  valor: number;
  pessoaId: string | null;
  pessoaNome: string;
  contaId: string | null;
  contaNome: string;
  categoriaId: string | null;
  subcategoriaId: string | null;
  categoriaNome: string;
  categoriaCor: string | null;
  formaPagamento: string | null;
  observacoes: string | null;
  status: StatusMovimentacao;
}

export interface MovimentacaoCreatePayload {
  tipo: TipoMovimentacao;
  descricao: string;
  valor: number;
  dataCompetencia: string;
  dataPagamentoRecebimento?: string | null;
  categoriaId?: string | null;
  subcategoriaId?: string | null;
  contaId?: string | null;
  formaPagamento?: string | null;
  observacoes?: string | null;
  status?: StatusMovimentacao;
}

export type MovimentacaoUpdatePayload = MovimentacaoCreatePayload;

export interface MovimentacaoFiltros {
  tipo?: TipoMovimentacao | '';
  categoriaId?: string;
  contaId?: string;
  status?: StatusMovimentacao | '';
  busca?: string;
  inicio?: string;
  fim?: string;
}

export interface Transferencia {
  id: string;
  dataTransferencia: string;
  contaOrigemNome: string;
  contaDestinoNome: string;
  valor: number;
  observacao: string | null;
  status: string;
}

export interface TransferenciaPayload {
  contaOrigemId: string;
  contaDestinoId: string;
  valor: number;
  data: string;
  observacao?: string | null;
}

export interface OrcamentoCategoriaItem {
  orcamentoId: string | null;
  categoriaId: string;
  categoriaNome: string;
  categoriaCor: string;
  valorLimite: number | null;
  limiteEspecificoMes: number | null;
  limitePadraoCategoria: number | null;
  valorGasto: number;
  valorRestante: number | null;
  percentualConsumido: number;
  quantidadeTransacoes: number;
  status: 'SEM_LIMITE' | 'OK' | 'ATENCAO' | 'EXCEDIDO';
}

export interface OrcamentoMensalResumo {
  ano: number;
  mes: number;
  totalOrcado: number;
  totalGasto: number;
  totalGastoComOrcamento: number;
  totalRestante: number;
  percentualGeral: number;
  categorias: OrcamentoCategoriaItem[];
}

export interface OrcamentoPayload {
  categoriaId: string;
  ano: number;
  mes: number;
  valorLimite: number;
  aplicarComoPadrao?: boolean;
}

export interface ReservaFinanceira {
  id: string;
  nome: string;
  descricao: string | null;
  nomeDono: string;
  saldo: number;
  objetivoValor: number | null;
  percentualAtingido: number;
  ativa: boolean;
}

export interface ReservaCreatePayload {
  nome: string;
  descricao?: string | null;
  objetivoValor?: number | null;
  saldoInicial?: number;
}

export interface ReservaUpdatePayload {
  nome: string;
  descricao?: string | null;
  objetivoValor?: number | null;
}

export interface MovimentacaoReservaPayload {
  contaId: string;
  valor: number;
  data: string;
  observacao?: string | null;
}

export interface DashboardResumo {
  ano: number;
  mes: number;
  entradasMes: number;
  despesasMes: number;
  resultadoMes: number;
  taxaPoupanca: number;
  saldoContas: number;
  totalReservas: number;
  patrimonioLiquido: number;
  dividasPagar: number;
  valoresReceber: number;
  faturasAbertas: number;
  parcelasFuturas: number;
  recorrenciasProximas: number;
  contas: ContaFinanceira[];
  cartoes: CartaoCredito[];
  reservas: ReservaFinanceira[];
  gastosPorCategoria: OrcamentoCategoriaItem[];
  transacoesRecentes: Movimentacao[];
}

export interface EvolucaoMensalItem {
  ano: number;
  mes: number;
  competencia: string;
  label: string;
  entradas: number;
  despesas: number;
  resultado: number;
}

export interface RelatorioGerado {
  arquivo: string;
  formato: string;
  downloadUrl: string;
}

export interface YearMonthState {
  ano: number;
  mes: number;
}
