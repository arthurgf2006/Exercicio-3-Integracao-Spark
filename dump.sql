-- Cria a tabela e também uma SEQUENCE de ID porque usamos "SERIAL"
CREATE TABLE IF NOT EXISTS usuario (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL
);

-- Insere dados iniciais didáticos para vermos logo de cara as tabelas povoadas
INSERT INTO usuario (nome, email, senha) VALUES ('João Silva', 'joao@email.com', '123456');
INSERT INTO usuario (nome, email, senha) VALUES ('Maria Souza', 'maria@email.com', '654321');
