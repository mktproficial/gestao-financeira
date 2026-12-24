-- V2__orcamentos_e_categorias.sql
-- Adiciona cor e limite mensal padrao em categorias + tabela de orcamentos mensais por categoria

ALTER TABLE categorias ADD COLUMN cor VARCHAR(20) NULL;
ALTER TABLE categorias ADD COLUMN limite_mensal DECIMAL(19,2) NULL;

CREATE TABLE orcamentos_categoria (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    categoria_id VARCHAR(36) NOT NULL,
    competencia_ano INT NOT NULL,
    competencia_mes INT NOT NULL,
    valor_limite DECIMAL(19,2) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_orc_categoria FOREIGN KEY (categoria_id) REFERENCES categorias(id),
    CONSTRAINT uk_orc_cat_comp UNIQUE (categoria_id, competencia_ano, competencia_mes)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_orc_comp ON orcamentos_categoria(competencia_ano, competencia_mes);

-- Cores sutis padrao para categorias iniciais
UPDATE categorias SET cor = '#F59E0B' WHERE nome = 'Alimentação e supermercado';
UPDATE categorias SET cor = '#FB923C' WHERE nome = 'Restaurantes e lanches';
UPDATE categorias SET cor = '#6366F1' WHERE nome = 'Moradia';
UPDATE categorias SET cor = '#38BDF8' WHERE nome = 'Água, energia e gás';
UPDATE categorias SET cor = '#818CF8' WHERE nome = 'Internet e telefonia';
UPDATE categorias SET cor = '#EF4444' WHERE nome = 'Saúde e farmácia';
UPDATE categorias SET cor = '#14B8A6' WHERE nome = 'Transporte e combustível';
UPDATE categorias SET cor = '#EC4899' WHERE nome = 'Roupas e calçados';
UPDATE categorias SET cor = '#8B5CF6' WHERE nome = 'Lazer e entretenimento';
UPDATE categorias SET cor = '#3B82F6' WHERE nome = 'Educação';
UPDATE categorias SET cor = '#A855F7' WHERE nome = 'Assinaturas';
UPDATE categorias SET cor = '#64748B' WHERE nome = 'Compras diversas';
UPDATE categorias SET cor = '#F43F5E' WHERE nome = 'Impostos e taxas';
UPDATE categorias SET cor = '#0EA5E9' WHERE nome = 'Serviços' AND tipo = 'DESPESA';
UPDATE categorias SET cor = '#D946EF' WHERE nome = 'Cuidados pessoais';
UPDATE categorias SET cor = '#84CC16' WHERE nome = 'Animais de estimação';
UPDATE categorias SET cor = '#EAB308' WHERE nome = 'Manutenção e reparos';
UPDATE categorias SET cor = '#F472B6' WHERE nome = 'Presentes';
UPDATE categorias SET cor = '#94A3B8' WHERE nome = 'Outros';

UPDATE categorias SET cor = '#10B981' WHERE nome = 'Salário';
UPDATE categorias SET cor = '#34D399' WHERE nome = 'Aposentadoria';
UPDATE categorias SET cor = '#2DD4BF' WHERE nome = 'Benefícios';
UPDATE categorias SET cor = '#22C55E' WHERE nome = 'Renda extra';
UPDATE categorias SET cor = '#059669' WHERE nome = 'Aluguel recebido';
UPDATE categorias SET cor = '#06B6D4' WHERE nome = 'Serviços' AND tipo = 'ENTRADA';
UPDATE categorias SET cor = '#14B8A6' WHERE nome = 'Vendas';
UPDATE categorias SET cor = '#6EE7B7' WHERE nome = 'Outras receitas';
