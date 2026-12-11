DROP DATABASE IF EXISTS sistema_agendamento;

CREATE DATABASE sistema_agendamento
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE sistema_agendamento;

CREATE TABLE pessoa (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    idade INT NOT NULL,
    altura DECIMAL(3,2) NOT NULL,

    CONSTRAINT chk_idade
        CHECK (idade >= 0),

    CONSTRAINT chk_altura
        CHECK (altura > 0)
);

CREATE TABLE usuario (
    id INT PRIMARY KEY,
    email VARCHAR(150) NOT NULL UNIQUE,
    telefone VARCHAR(20),

    CONSTRAINT fk_usuario_pessoa
        FOREIGN KEY (id)
        REFERENCES pessoa(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE TABLE administrador (
    id INT PRIMARY KEY,
    nivel_acesso VARCHAR(30) NOT NULL,

    CONSTRAINT fk_admin_pessoa
        FOREIGN KEY (id)
        REFERENCES pessoa(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE TABLE espaco_esportivo (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    endereco VARCHAR(200) NOT NULL,
    modalidade VARCHAR(100) NOT NULL,
    valor_hora DECIMAL(10,2) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT chk_valor_hora
        CHECK (valor_hora >= 0)
);

CREATE TABLE agendamento (
    id INT AUTO_INCREMENT PRIMARY KEY,
    data DATE NOT NULL,
    horario TIME NOT NULL,

    status ENUM(
        'PENDENTE',
        'CONFIRMADO',
        'CANCELADO'
    ) NOT NULL DEFAULT 'PENDENTE',

    usuario_id INT NOT NULL,
    espaco_id INT NOT NULL,

    CONSTRAINT fk_agendamento_usuario
        FOREIGN KEY (usuario_id)
        REFERENCES usuario(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT fk_agendamento_espaco
        FOREIGN KEY (espaco_id)
        REFERENCES espaco_esportivo(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
);

CREATE INDEX idx_agendamento_usuario
ON agendamento(usuario_id);

CREATE INDEX idx_agendamento_espaco
ON agendamento(espaco_id);

CREATE INDEX idx_agendamento_data
ON agendamento(data);

CREATE INDEX idx_agendamento_disponibilidade
ON agendamento(espaco_id, data, horario, status);

CREATE UNIQUE INDEX uq_agendamento_horario
ON agendamento(espaco_id, data, horario);

DELIMITER //

CREATE PROCEDURE cadastrar_pessoa(
    IN p_nome VARCHAR(100),
    IN p_idade INT,
    IN p_altura DECIMAL(3,2)
)
BEGIN

    INSERT INTO pessoa (
        nome,
        idade,
        altura
    )
    VALUES (
        p_nome,
        p_idade,
        p_altura
    );

END //

DELIMITER ;

DELIMITER //

CREATE PROCEDURE cadastrar_usuario(
    IN p_nome VARCHAR(100),
    IN p_idade INT,
    IN p_altura DECIMAL(3,2),
    IN p_email VARCHAR(150),
    IN p_telefone VARCHAR(20)
)
BEGIN

    DECLARE novo_id INT;

    START TRANSACTION;

    INSERT INTO pessoa (
        nome,
        idade,
        altura
    )
    VALUES (
        p_nome,
        p_idade,
        p_altura
    );

    SET novo_id = LAST_INSERT_ID();

    INSERT INTO usuario (
        id,
        email,
        telefone
    )
    VALUES (
        novo_id,
        p_email,
        p_telefone
    );

    COMMIT;

END //

DELIMITER ;

DELIMITER //

CREATE PROCEDURE cadastrar_administrador(
    IN p_nome VARCHAR(100),
    IN p_idade INT,
    IN p_altura DECIMAL(3,2),
    IN p_nivel_acesso VARCHAR(30)
)
BEGIN

    DECLARE novo_id INT;

    START TRANSACTION;

    INSERT INTO pessoa (
        nome,
        idade,
        altura
    )
    VALUES (
        p_nome,
        p_idade,
        p_altura
    );

    SET novo_id = LAST_INSERT_ID();

    INSERT INTO administrador (
        id,
        nivel_acesso
    )
    VALUES (
        novo_id,
        p_nivel_acesso
    );

    COMMIT;

END //

DELIMITER ;

DELIMITER //

CREATE PROCEDURE cadastrar_espaco(
    IN p_nome VARCHAR(100),
    IN p_endereco VARCHAR(200),
    IN p_modalidade VARCHAR(100),
    IN p_valor_hora DECIMAL(10,2)
)
BEGIN

    INSERT INTO espaco_esportivo (
        nome,
        endereco,
        modalidade,
        valor_hora,
        ativo
    )
    VALUES (
        p_nome,
        p_endereco,
        p_modalidade,
        p_valor_hora,
        TRUE
    );

END //

DELIMITER ;

DELIMITER //

CREATE PROCEDURE verificar_disponibilidade(
    IN p_espaco_id INT,
    IN p_data DATE,
    IN p_horario TIME
)
BEGIN

    SELECT
        CASE
            WHEN EXISTS (
                SELECT 1
                FROM espaco_esportivo
                WHERE id = p_espaco_id
                AND ativo = TRUE
            )
            AND p_data >= CURDATE()
            AND NOT EXISTS (
                SELECT 1
                FROM agendamento
                WHERE espaco_id = p_espaco_id
                AND data = p_data
                AND horario = p_horario
                AND status <> 'CANCELADO'
            )
            THEN 'DISPONIVEL'

            ELSE 'INDISPONIVEL'
        END AS disponibilidade;

END //

DELIMITER ;

DELIMITER //

CREATE PROCEDURE realizar_agendamento(
    IN p_usuario_id INT,
    IN p_espaco_id INT,
    IN p_data DATE,
    IN p_horario TIME
)
BEGIN

    DECLARE quantidade INT;

    -- Verificar usuário
    IF NOT EXISTS (
        SELECT 1
        FROM usuario
        WHERE id = p_usuario_id
    ) THEN

        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Usuario nao encontrado';

    END IF;


    -- Verificar espaço
    IF NOT EXISTS (
        SELECT 1
        FROM espaco_esportivo
        WHERE id = p_espaco_id
        AND ativo = TRUE
    ) THEN

        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Espaco inexistente ou inativo';

    END IF;


    -- Verificar data
    IF p_data < CURDATE() THEN

        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'A data nao pode ser anterior a hoje';

    END IF;


    -- Verificar conflito
    SELECT COUNT(*)
    INTO quantidade
    FROM agendamento
    WHERE espaco_id = p_espaco_id
      AND data = p_data
      AND horario = p_horario
      AND status <> 'CANCELADO';


    IF quantidade > 0 THEN

        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Horario indisponivel';

    END IF;


    -- Criar agendamento
    INSERT INTO agendamento (
        data,
        horario,
        status,
        usuario_id,
        espaco_id
    )
    VALUES (
        p_data,
        p_horario,
        'PENDENTE',
        p_usuario_id,
        p_espaco_id
    );

END //

DELIMITER ;

DELIMITER //

CREATE PROCEDURE cancelar_agendamento(
    IN p_id INT
)
BEGIN

    UPDATE agendamento
    SET status = 'CANCELADO'
    WHERE id = p_id;

END //

DELIMITER ;

DELIMITER //

CREATE PROCEDURE atualizar_status(
    IN p_id INT,
    IN p_status VARCHAR(20)
)
BEGIN

    IF p_status NOT IN (
        'PENDENTE',
        'CONFIRMADO',
        'CANCELADO'
    ) THEN

        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Status invalido';

    END IF;


    UPDATE agendamento
    SET status = p_status
    WHERE id = p_id;

END //

DELIMITER ;

DELIMITER //

CREATE PROCEDURE atualizar_pessoa(
    IN p_id INT,
    IN p_nome VARCHAR(100),
    IN p_idade INT,
    IN p_altura DECIMAL(3,2)
)
BEGIN

    UPDATE pessoa
    SET
        nome = p_nome,
        idade = p_idade,
        altura = p_altura
    WHERE id = p_id;

END //

DELIMITER ;

DELIMITER //

CREATE PROCEDURE atualizar_usuario(
    IN p_id INT,
    IN p_nome VARCHAR(100),
    IN p_idade INT,
    IN p_altura DECIMAL(3,2),
    IN p_email VARCHAR(150),
    IN p_telefone VARCHAR(20)
)
BEGIN

    START TRANSACTION;

    UPDATE pessoa
    SET
        nome = p_nome,
        idade = p_idade,
        altura = p_altura
    WHERE id = p_id;


    UPDATE usuario
    SET
        email = p_email,
        telefone = p_telefone
    WHERE id = p_id;

    COMMIT;

END //

DELIMITER ;

DELIMITER //

CREATE PROCEDURE atualizar_administrador(
    IN p_id INT,
    IN p_nome VARCHAR(100),
    IN p_idade INT,
    IN p_altura DECIMAL(3,2),
    IN p_nivel_acesso VARCHAR(30)
)
BEGIN

    START TRANSACTION;

    UPDATE pessoa
    SET
        nome = p_nome,
        idade = p_idade,
        altura = p_altura
    WHERE id = p_id;


    UPDATE administrador
    SET
        nivel_acesso = p_nivel_acesso
    WHERE id = p_id;

    COMMIT;

END //

DELIMITER ;

DELIMITER //

CREATE PROCEDURE atualizar_espaco(
    IN p_id INT,
    IN p_nome VARCHAR(100),
    IN p_endereco VARCHAR(200),
    IN p_modalidade VARCHAR(100),
    IN p_valor_hora DECIMAL(10,2),
    IN p_ativo BOOLEAN
)
BEGIN

    UPDATE espaco_esportivo
    SET
        nome = p_nome,
        endereco = p_endereco,
        modalidade = p_modalidade,
        valor_hora = p_valor_hora,
        ativo = p_ativo
    WHERE id = p_id;

END //

DELIMITER ;

DELIMITER //

CREATE PROCEDURE excluir_pessoa(
    IN p_id INT
)
BEGIN

    DELETE FROM pessoa
    WHERE id = p_id;

END //

DELIMITER ;

DELIMITER //

CREATE PROCEDURE excluir_espaco(
    IN p_id INT
)
BEGIN

    DELETE FROM espaco_esportivo
    WHERE id = p_id;

END //

DELIMITER ;

DELIMITER //

CREATE PROCEDURE excluir_agendamento(
    IN p_id INT
)
BEGIN

    DELETE FROM agendamento
    WHERE id = p_id;

END //

DELIMITER ;

CREATE VIEW lista_usuarios AS
SELECT
    p.id,
    p.nome,
    p.idade,
    p.altura,
    u.email,
    u.telefone
FROM pessoa p
INNER JOIN usuario u
    ON p.id = u.id;

CREATE VIEW lista_administradores AS
SELECT
    p.id,
    p.nome,
    p.idade,
    p.altura,
    a.nivel_acesso
FROM pessoa p
INNER JOIN administrador a
    ON p.id = a.id;

CREATE VIEW lista_espacos AS
SELECT
    id,
    nome,
    endereco,
    modalidade,
    valor_hora,
    ativo
FROM espaco_esportivo;

CREATE VIEW lista_agendamentos AS
SELECT
    a.id AS agendamento_id,
    a.data,
    a.horario,
    a.status,

    p.id AS usuario_id,
    p.nome AS usuario_nome,
    p.idade AS usuario_idade,
    p.altura AS usuario_altura,

    u.email,
    u.telefone,

    e.id AS espaco_id,
    e.nome AS espaco_nome,
    e.endereco,
    e.modalidade,
    e.valor_hora,
    e.ativo

FROM agendamento a

INNER JOIN usuario u
    ON a.usuario_id = u.id

INNER JOIN pessoa p
    ON u.id = p.id

INNER JOIN espaco_esportivo e
    ON a.espaco_id = e.id;

CREATE VIEW agenda_completa AS
SELECT *
FROM lista_agendamentos
ORDER BY data, horario;
