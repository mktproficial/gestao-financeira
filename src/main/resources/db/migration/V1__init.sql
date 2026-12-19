-- V1__init.sql
CREATE TABLE pessoas (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    apelido VARCHAR(80),
    telefone VARCHAR(40),
    observacoes TEXT,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE grupos_familiares (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    descricao TEXT,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE grupo_membros (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    grupo_id VARCHAR(36) NOT NULL,
    pessoa_id VARCHAR(36) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    data_entrada DATE NOT NULL,
    data_saida DATE NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_gm_grupo FOREIGN KEY (grupo_id) REFERENCES grupos_familiares(id),
    CONSTRAINT fk_gm_pessoa FOREIGN KEY (pessoa_id) REFERENCES pessoas(id),
    CONSTRAINT uk_gm_grupo_pessoa UNIQUE (grupo_id, pessoa_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE categorias (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    tipo VARCHAR(20) NOT NULL, -- ENTRADA, DESPESA
    parent_id VARCHAR(36) NULL,
    ativa BOOLEAN NOT NULL DEFAULT TRUE,
    padrao BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_cat_parent FOREIGN KEY (parent_id) REFERENCES categorias(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE contas_financeiras (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    tipo VARCHAR(40) NOT NULL, -- CORRENTE, POUPANCA, DIGITAL, DINHEIRO, TRADICIONAL, OUTRA
    instituicao VARCHAR(120),
    pessoa_id VARCHAR(36) NULL,
    grupo_id VARCHAR(36) NULL,
    saldo_inicial DECIMAL(19,2) NOT NULL DEFAULT 0.00,
    data_referencia_saldo DATE NOT NULL,
    permite_saldo_negativo BOOLEAN NOT NULL DEFAULT FALSE,
    ativa BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_conta_pessoa FOREIGN KEY (pessoa_id) REFERENCES pessoas(id),
    CONSTRAINT fk_conta_grupo FOREIGN KEY (grupo_id) REFERENCES grupos_familiares(id),
    CONSTRAINT ck_conta_owner CHECK ((pessoa_id IS NOT NULL AND grupo_id IS NULL) OR (pessoa_id IS NULL AND grupo_id IS NOT NULL))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE cartoes_credito (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    instituicao VARCHAR(120),
    titular_pessoa_id VARCHAR(36) NOT NULL,
    limite_total DECIMAL(19,2) NOT NULL,
    dia_fechamento INT NOT NULL,
    dia_vencimento INT NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_cartao_titular FOREIGN KEY (titular_pessoa_id) REFERENCES pessoas(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE faturas_cartao (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    cartao_id VARCHAR(36) NOT NULL,
    competencia_ano INT NOT NULL,
    competencia_mes INT NOT NULL,
    data_fechamento DATE NOT NULL,
    data_vencimento DATE NOT NULL,
    valor_total DECIMAL(19,2) NOT NULL DEFAULT 0.00,
    valor_pago DECIMAL(19,2) NOT NULL DEFAULT 0.00,
    status VARCHAR(20) NOT NULL, -- ABERTA, FECHADA, PAGA, PARCIAL
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_fatura_cartao FOREIGN KEY (cartao_id) REFERENCES cartoes_credito(id),
    CONSTRAINT uk_fatura_comp UNIQUE (cartao_id, competencia_ano, competencia_mes)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE compras_parceladas (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    descricao VARCHAR(200) NOT NULL,
    valor_total DECIMAL(19,2) NOT NULL,
    quantidade_parcelas INT NOT NULL,
    data_compra DATE NOT NULL,
    primeira_competencia DATE NOT NULL,
    pessoa_id VARCHAR(36) NOT NULL,
    conta_id VARCHAR(36) NULL,
    cartao_id VARCHAR(36) NULL,
    categoria_id VARCHAR(36) NULL,
    grupo_id VARCHAR(36) NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_cp_pessoa FOREIGN KEY (pessoa_id) REFERENCES pessoas(id),
    CONSTRAINT fk_cp_conta FOREIGN KEY (conta_id) REFERENCES contas_financeiras(id),
    CONSTRAINT fk_cp_cartao FOREIGN KEY (cartao_id) REFERENCES cartoes_credito(id),
    CONSTRAINT fk_cp_categoria FOREIGN KEY (categoria_id) REFERENCES categorias(id),
    CONSTRAINT fk_cp_grupo FOREIGN KEY (grupo_id) REFERENCES grupos_familiares(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE parcelas (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    compra_parcelada_id VARCHAR(36) NOT NULL,
    numero_parcela INT NOT NULL,
    valor DECIMAL(19,2) NOT NULL,
    data_vencimento DATE NOT NULL,
    data_pagamento DATE NULL,
    status VARCHAR(20) NOT NULL, -- PENDENTE, PAGA, VENCIDA, ANTECIPADA, CANCELADA
    fatura_id VARCHAR(36) NULL,
    movimentacao_id VARCHAR(36) NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_parcela_compra FOREIGN KEY (compra_parcelada_id) REFERENCES compras_parceladas(id),
    CONSTRAINT fk_parcela_fatura FOREIGN KEY (fatura_id) REFERENCES faturas_cartao(id),
    CONSTRAINT uk_parcela_num UNIQUE (compra_parcelada_id, numero_parcela)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE movimentacoes (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    tipo VARCHAR(20) NOT NULL, -- ENTRADA, DESPESA
    descricao VARCHAR(200) NOT NULL,
    valor DECIMAL(19,2) NOT NULL,
    data_competencia DATE NOT NULL,
    data_caixa DATE NULL,
    data_pagamento_recebimento DATE NULL,
    categoria_id VARCHAR(36) NULL,
    subcategoria_id VARCHAR(36) NULL,
    pessoa_id VARCHAR(36) NOT NULL,
    conta_id VARCHAR(36) NULL,
    cartao_id VARCHAR(36) NULL,
    fatura_id VARCHAR(36) NULL,
    grupo_id VARCHAR(36) NULL,
    forma_pagamento VARCHAR(40),
    observacoes TEXT,
    status VARCHAR(20) NOT NULL, -- PENDENTE, EFETIVADA, CANCELADA
    recorrencia_lancamento_id VARCHAR(36) NULL,
    compra_parcelada_id VARCHAR(36) NULL,
    parcela_id VARCHAR(36) NULL,
    referencia_tipo VARCHAR(40) NULL, -- NORMAL, PARCELA_CARTAO, PARCELA_DIRETA, AJUSTE
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_mov_categoria FOREIGN KEY (categoria_id) REFERENCES categorias(id),
    CONSTRAINT fk_mov_subcategoria FOREIGN KEY (subcategoria_id) REFERENCES categorias(id),
    CONSTRAINT fk_mov_pessoa FOREIGN KEY (pessoa_id) REFERENCES pessoas(id),
    CONSTRAINT fk_mov_conta FOREIGN KEY (conta_id) REFERENCES contas_financeiras(id),
    CONSTRAINT fk_mov_cartao FOREIGN KEY (cartao_id) REFERENCES cartoes_credito(id),
    CONSTRAINT fk_mov_fatura FOREIGN KEY (fatura_id) REFERENCES faturas_cartao(id),
    CONSTRAINT fk_mov_grupo FOREIGN KEY (grupo_id) REFERENCES grupos_familiares(id),
    CONSTRAINT fk_mov_compra FOREIGN KEY (compra_parcelada_id) REFERENCES compras_parceladas(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE parcelas ADD CONSTRAINT fk_parcela_mov FOREIGN KEY (movimentacao_id) REFERENCES movimentacoes(id);

CREATE TABLE participacoes_despesa (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    movimentacao_id VARCHAR(36) NOT NULL,
    pessoa_id VARCHAR(36) NOT NULL,
    valor_responsabilidade DECIMAL(19,2) NOT NULL,
    percentual DECIMAL(7,4) NULL,
    valor_pago DECIMAL(19,2) NOT NULL DEFAULT 0.00,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_pd_mov FOREIGN KEY (movimentacao_id) REFERENCES movimentacoes(id),
    CONSTRAINT fk_pd_pessoa FOREIGN KEY (pessoa_id) REFERENCES pessoas(id),
    CONSTRAINT uk_pd_mov_pessoa UNIQUE (movimentacao_id, pessoa_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE acertos_participantes (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    movimentacao_id VARCHAR(36) NULL,
    de_pessoa_id VARCHAR(36) NOT NULL,
    para_pessoa_id VARCHAR(36) NOT NULL,
    valor DECIMAL(19,2) NOT NULL,
    data DATE NOT NULL,
    conta_origem_id VARCHAR(36) NULL,
    conta_destino_id VARCHAR(36) NULL,
    observacao TEXT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_acerto_mov FOREIGN KEY (movimentacao_id) REFERENCES movimentacoes(id),
    CONSTRAINT fk_acerto_de FOREIGN KEY (de_pessoa_id) REFERENCES pessoas(id),
    CONSTRAINT fk_acerto_para FOREIGN KEY (para_pessoa_id) REFERENCES pessoas(id),
    CONSTRAINT fk_acerto_conta_o FOREIGN KEY (conta_origem_id) REFERENCES contas_financeiras(id),
    CONSTRAINT fk_acerto_conta_d FOREIGN KEY (conta_destino_id) REFERENCES contas_financeiras(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE transferencias (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    conta_origem_id VARCHAR(36) NOT NULL,
    conta_destino_id VARCHAR(36) NOT NULL,
    valor DECIMAL(19,2) NOT NULL,
    data_transferencia DATE NOT NULL,
    observacao TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'EFETIVADA',
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_transf_origem FOREIGN KEY (conta_origem_id) REFERENCES contas_financeiras(id),
    CONSTRAINT fk_transf_destino FOREIGN KEY (conta_destino_id) REFERENCES contas_financeiras(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE contas_recorrentes (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    tipo VARCHAR(20) NOT NULL, -- ENTRADA, DESPESA
    valor_previsto DECIMAL(19,2) NOT NULL,
    categoria_id VARCHAR(36) NULL,
    pessoa_id VARCHAR(36) NOT NULL,
    conta_id VARCHAR(36) NULL,
    grupo_id VARCHAR(36) NULL,
    periodicidade VARCHAR(20) NOT NULL, -- DIARIA, SEMANAL, QUINZENAL, MENSAL, BIMESTRAL, TRIMESTRAL, SEMESTRAL, ANUAL, PERSONALIZADA
    intervalo_dias INT NULL,
    dia_vencimento INT NULL,
    data_inicio DATE NOT NULL,
    data_fim DATE NULL,
    ativa BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_rec_cat FOREIGN KEY (categoria_id) REFERENCES categorias(id),
    CONSTRAINT fk_rec_pessoa FOREIGN KEY (pessoa_id) REFERENCES pessoas(id),
    CONSTRAINT fk_rec_conta FOREIGN KEY (conta_id) REFERENCES contas_financeiras(id),
    CONSTRAINT fk_rec_grupo FOREIGN KEY (grupo_id) REFERENCES grupos_familiares(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE lancamentos_recorrentes (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    conta_recorrente_id VARCHAR(36) NOT NULL,
    competencia VARCHAR(7) NOT NULL, -- YYYY-MM ou YYYY-WW conforme periodicidade
    data_prevista DATE NOT NULL,
    valor_previsto DECIMAL(19,2) NOT NULL,
    status VARCHAR(20) NOT NULL, -- PENDENTE, GERADO, PAGO, CANCELADO, IGNORADO
    movimentacao_id VARCHAR(36) NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_lr_rec FOREIGN KEY (conta_recorrente_id) REFERENCES contas_recorrentes(id),
    CONSTRAINT fk_lr_mov FOREIGN KEY (movimentacao_id) REFERENCES movimentacoes(id),
    CONSTRAINT uk_lr_comp UNIQUE (conta_recorrente_id, competencia)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE movimentacoes ADD CONSTRAINT fk_mov_lr FOREIGN KEY (recorrencia_lancamento_id) REFERENCES lancamentos_recorrentes(id);

CREATE TABLE reservas_financeiras (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    descricao TEXT,
    pessoa_id VARCHAR(36) NULL,
    grupo_id VARCHAR(36) NULL,
    objetivo_valor DECIMAL(19,2) NULL,
    saldo DECIMAL(19,2) NOT NULL DEFAULT 0.00,
    ativa BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_res_pessoa FOREIGN KEY (pessoa_id) REFERENCES pessoas(id),
    CONSTRAINT fk_res_grupo FOREIGN KEY (grupo_id) REFERENCES grupos_familiares(id),
    CONSTRAINT ck_res_owner CHECK ((pessoa_id IS NOT NULL AND grupo_id IS NULL) OR (pessoa_id IS NULL AND grupo_id IS NOT NULL))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE movimentacoes_reserva (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    reserva_id VARCHAR(36) NOT NULL,
    conta_id VARCHAR(36) NOT NULL,
    tipo VARCHAR(20) NOT NULL, -- DEPOSITO, RETIRADA
    valor DECIMAL(19,2) NOT NULL,
    data DATE NOT NULL,
    observacao TEXT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_mr_reserva FOREIGN KEY (reserva_id) REFERENCES reservas_financeiras(id),
    CONSTRAINT fk_mr_conta FOREIGN KEY (conta_id) REFERENCES contas_financeiras(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE dividas (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    descricao VARCHAR(200) NOT NULL,
    tipo VARCHAR(30) NOT NULL, -- BANCARIA, FINANCIAMENTO, LOJA, PESSOAL, FAMILIAR, TERCEIROS, OUTRO
    natureza VARCHAR(20) NOT NULL, -- PAGAR, RECEBER
    credor VARCHAR(120) NOT NULL,
    devedor VARCHAR(120) NOT NULL,
    pessoa_relacionada_id VARCHAR(36) NULL,
    valor_original DECIMAL(19,2) NOT NULL,
    saldo_pendente DECIMAL(19,2) NOT NULL,
    taxa_juros_mensal DECIMAL(7,4) NULL,
    quantidade_parcelas INT NULL,
    data_inicio DATE NOT NULL,
    status VARCHAR(20) NOT NULL, -- ABERTA, QUITADA, ATRASADA, CANCELADA
    observacoes TEXT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_div_pessoa FOREIGN KEY (pessoa_relacionada_id) REFERENCES pessoas(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE parcelas_divida (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    divida_id VARCHAR(36) NOT NULL,
    numero_parcela INT NOT NULL,
    valor_parcela DECIMAL(19,2) NOT NULL,
    data_vencimento DATE NOT NULL,
    status VARCHAR(20) NOT NULL, -- PENDENTE, PAGA, ATRASADA, PARCIAL
    valor_pago DECIMAL(19,2) NOT NULL DEFAULT 0.00,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_pdiv_divida FOREIGN KEY (divida_id) REFERENCES dividas(id),
    CONSTRAINT uk_pdiv UNIQUE (divida_id, numero_parcela)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE pagamentos_divida (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    divida_id VARCHAR(36) NOT NULL,
    parcela_divida_id VARCHAR(36) NULL,
    conta_id VARCHAR(36) NULL,
    data_pagamento DATE NOT NULL,
    valor_principal DECIMAL(19,2) NOT NULL DEFAULT 0.00,
    valor_juros DECIMAL(19,2) NOT NULL DEFAULT 0.00,
    valor_multa DECIMAL(19,2) NOT NULL DEFAULT 0.00,
    valor_desconto DECIMAL(19,2) NOT NULL DEFAULT 0.00,
    valor_total DECIMAL(19,2) NOT NULL,
    observacao TEXT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_pgdiv_divida FOREIGN KEY (divida_id) REFERENCES dividas(id),
    CONSTRAINT fk_pgdiv_parcela FOREIGN KEY (parcela_divida_id) REFERENCES parcelas_divida(id),
    CONSTRAINT fk_pgdiv_conta FOREIGN KEY (conta_id) REFERENCES contas_financeiras(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE pagamentos_fatura (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    fatura_id VARCHAR(36) NOT NULL,
    conta_id VARCHAR(36) NOT NULL,
    data_pagamento DATE NOT NULL,
    valor DECIMAL(19,2) NOT NULL,
    observacao TEXT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_pf_fatura FOREIGN KEY (fatura_id) REFERENCES faturas_cartao(id),
    CONSTRAINT fk_pf_conta FOREIGN KEY (conta_id) REFERENCES contas_financeiras(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE auditoria (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    entidade VARCHAR(80) NOT NULL,
    entidade_id VARCHAR(36) NOT NULL,
    operacao VARCHAR(30) NOT NULL,
    valores_anteriores JSON NULL,
    valores_posteriores JSON NULL,
    justificativa TEXT,
    data_hora DATETIME(6) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE configuracoes (
    chave VARCHAR(100) NOT NULL PRIMARY KEY,
    valor TEXT NOT NULL,
    updated_at DATETIME(6) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE backup_historico (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    caminho_arquivo VARCHAR(500) NOT NULL,
    tipo VARCHAR(20) NOT NULL, -- MANUAL, AUTOMATICO, PREVENTIVO
    tamanho_bytes BIGINT NULL,
    status VARCHAR(20) NOT NULL, -- SUCESSO, FALHA
    mensagem TEXT,
    criado_em DATETIME(6) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Indices
CREATE INDEX idx_gm_pessoa ON grupo_membros(pessoa_id);
CREATE INDEX idx_conta_pessoa ON contas_financeiras(pessoa_id);
CREATE INDEX idx_conta_grupo ON contas_financeiras(grupo_id);
CREATE INDEX idx_mov_pessoa_data ON movimentacoes(pessoa_id, data_competencia);
CREATE INDEX idx_mov_conta_data ON movimentacoes(conta_id, data_caixa);
CREATE INDEX idx_mov_grupo ON movimentacoes(grupo_id);
CREATE INDEX idx_mov_categoria ON movimentacoes(categoria_id);
CREATE INDEX idx_mov_status ON movimentacoes(status);
CREATE INDEX idx_parcela_compra ON parcelas(compra_parcelada_id);
CREATE INDEX idx_parcela_venc ON parcelas(data_vencimento, status);
CREATE INDEX idx_lr_prevista ON lancamentos_recorrentes(data_prevista, status);
CREATE INDEX idx_fatura_cartao ON faturas_cartao(cartao_id);
CREATE INDEX idx_divida_pessoa ON dividas(pessoa_relacionada_id);
CREATE INDEX idx_aud_entidade ON auditoria(entidade, entidade_id);

-- Categorias padrao
INSERT INTO categorias (id, nome, tipo, parent_id, ativa, padrao, created_at, updated_at) VALUES
(UUID(), 'Alimentação e supermercado', 'DESPESA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Restaurantes e lanches', 'DESPESA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Moradia', 'DESPESA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Água, energia e gás', 'DESPESA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Internet e telefonia', 'DESPESA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Saúde e farmácia', 'DESPESA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Transporte e combustível', 'DESPESA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Roupas e calçados', 'DESPESA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Lazer e entretenimento', 'DESPESA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Educação', 'DESPESA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Assinaturas', 'DESPESA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Compras diversas', 'DESPESA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Impostos e taxas', 'DESPESA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Serviços', 'DESPESA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Cuidados pessoais', 'DESPESA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Animais de estimação', 'DESPESA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Manutenção e reparos', 'DESPESA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Presentes', 'DESPESA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Outros', 'DESPESA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Salário', 'ENTRADA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Aposentadoria', 'ENTRADA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Benefícios', 'ENTRADA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Renda extra', 'ENTRADA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Aluguel recebido', 'ENTRADA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Serviços', 'ENTRADA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Vendas', 'ENTRADA', NULL, TRUE, TRUE, NOW(6), NOW(6)),
(UUID(), 'Outras receitas', 'ENTRADA', NULL, TRUE, TRUE, NOW(6), NOW(6));



