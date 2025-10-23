-- Script SQL para criar o banco e tabelas da Padaria Fidelidade
-- Executar com um superusuário PostgreSQL

-- Cria database (executar com um superusuario)
-- CREATE DATABASE padaria;

-- Conectar no DB padaria e executar o restante:

-- Tabela de produtos
CREATE TABLE IF NOT EXISTS product (
  id SERIAL PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  price NUMERIC(10,2) NOT NULL,
  type VARCHAR(50) NOT NULL,
  stock INTEGER NOT NULL DEFAULT 0,
  redeemable BOOLEAN NOT NULL DEFAULT FALSE,
  points_cost INTEGER NULL
);

-- Tabela de clientes
CREATE TABLE IF NOT EXISTS client (
  id SERIAL PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  cpf VARCHAR(14) UNIQUE NOT NULL,
  phone VARCHAR(20),
  points INTEGER NOT NULL DEFAULT 0
);

-- Tabela de vendas
CREATE TABLE IF NOT EXISTS sale (
  id SERIAL PRIMARY KEY,
  client_id INTEGER REFERENCES client(id),
  total NUMERIC(12,2) NOT NULL,
  paid BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT (now())
);

-- Itens da venda
CREATE TABLE IF NOT EXISTS sale_item (
  id SERIAL PRIMARY KEY,
  sale_id INTEGER REFERENCES sale(id) ON DELETE CASCADE,
  product_id INTEGER REFERENCES product(id),
  quantity INTEGER NOT NULL,
  unit_price NUMERIC(10,2) NOT NULL
);

-- Inserts de exemplo
INSERT INTO product (name, price, type, stock, redeemable, points_cost)
VALUES
('Pão Francês', 0.50, 'pao', 200, FALSE, NULL),
('Cuca de Banana', 6.50, 'doce', 20, TRUE, 10),
('Café 300ml', 4.50, 'bebida', 50, TRUE, 5),
('Croissant', 3.50, 'pao', 15, TRUE, 7),
('Brigadeiro', 2.00, 'doce', 30, TRUE, 4),
('Suco Natural', 5.00, 'bebida', 25, FALSE, NULL)
ON CONFLICT DO NOTHING;

INSERT INTO client (name, cpf, phone, points)
VALUES
('João Silva', '123.456.789-00', '47999990000', 0),
('Maria Souza', '987.654.321-00', '47988880000', 0),
('Pedro Santos', '111.222.333-44', '47977770000', 15)
ON CONFLICT (cpf) DO NOTHING;
