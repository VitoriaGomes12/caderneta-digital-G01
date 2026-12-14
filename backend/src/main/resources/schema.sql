-- Tabela de alunos. COLAR no schema.sql do projecto (ficheiro partilhado:
-- avisar o B antes de mexer). Tem de vir DEPOIS da tabela "turma",
-- porque o aluno aponta para a turma (chave estrangeira).

CREATE TABLE IF NOT EXISTS aluno (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,  -- número gerado pela BD
    nome             TEXT    NOT NULL,
    numero_processo  TEXT    NOT NULL UNIQUE,            -- UNIQUE: não há dois iguais
    data_nascimento  TEXT    NOT NULL,                   -- guardada como AAAA-MM-DD
    contacto         TEXT,                               -- opcional
    turma_id         INTEGER,                            -- opcional (pode não ter turma)
    ativo            INTEGER NOT NULL DEFAULT 1 CHECK (ativo IN (0, 1)),
    FOREIGN KEY (turma_id) REFERENCES turma(id)
);
