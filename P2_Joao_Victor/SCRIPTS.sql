CREATE DATABASE IF NOT EXISTS rota_segura;
USE rota_segura;

-- Tabela de veículos 
CREATE TABLE IF NOT EXISTS carro (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tipo VARCHAR(20) NOT NULL DEFAULT 'Popular',
    marca VARCHAR(100) NOT NULL,
    modelo VARCHAR(100) NOT NULL,
    ano INT NOT NULL,
    cor VARCHAR(50),
    ocupado BOOLEAN NOT NULL DEFAULT FALSE
);

-- Tabela de clientes
CREATE TABLE IF NOT EXISTS cliente (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    cpf VARCHAR(20) NOT NULL,
    email VARCHAR(120) NOT NULL
);

-- Tabela de locações e fechamento de contratos
CREATE TABLE IF NOT EXISTS locacao (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id INT NOT NULL,
    carro_id INT NOT NULL,
    dias INT NOT NULL,
    valor_total DOUBLE NOT NULL,
    encerrada BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_locacao_cliente FOREIGN KEY (cliente_id) REFERENCES cliente(id),
    CONSTRAINT fk_locacao_carro FOREIGN KEY (carro_id) REFERENCES carro(id)
);

-- Carga inicial opcional para testes
INSERT INTO carro (tipo, marca, modelo, ano, cor, ocupado) VALUES
    ('Popular', 'Fiat', 'Mobi', 2023, 'Branco', FALSE),
    ('Sedan', 'Toyota', 'Corolla', 2024, 'Prata', FALSE),
    ('SUV', 'Hyundai', 'Creta', 2024, 'Preto', FALSE);

INSERT INTO cliente (nome, cpf, email) VALUES
    ('Maria Silva', '123.456.789-00', 'maria.silva@exemplo.com'),
    ('João Pereira', '987.654.321-11', 'joao.pereira@exemplo.com');