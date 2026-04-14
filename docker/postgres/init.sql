-- Dentro do PostgreSQL, criar o banco
CREATE DATABASE ingressos_db;

-- Inicialização do banco de dados
CREATE TABLE IF NOT EXISTS evento (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    ingressos_disponiveis INTEGER NOT NULL,
    versao INTEGER DEFAULT 0
);

-- Inserir dados iniciais (opcional, o Spring também faz)
INSERT INTO evento (nome, ingressos_disponiveis, versao) 
VALUES ('Rock in Rio 2024', 10, 0)
ON CONFLICT (id) DO NOTHING;

-- Criar índice para performance
CREATE INDEX idx_evento_estoque ON evento(ingressos_disponiveis);