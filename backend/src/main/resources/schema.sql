-- =========================================
-- CADERNETA DIGITAL DO COORDENADOR DE TURNO
-- Base de Dados: SQLite
-- =========================================

PRAGMA foreign_keys = ON;

-- 1. CURSOS
CREATE TABLE IF NOT EXISTS curso (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome VARCHAR(100) NOT NULL UNIQUE
);

-- 2. TURNOS
CREATE TABLE IF NOT EXISTS turno (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome VARCHAR(50) NOT NULL UNIQUE
);

-- 3. CLASSES
CREATE TABLE IF NOT EXISTS classe (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome VARCHAR(50) NOT NULL UNIQUE
);

-- 4. TURMAS
CREATE TABLE IF NOT EXISTS turma (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome VARCHAR(50) NOT NULL,
    curso_id INTEGER NOT NULL,
    turno_id INTEGER NOT NULL,
    classe_id INTEGER NOT NULL,

    FOREIGN KEY (curso_id) REFERENCES curso(id),
    FOREIGN KEY (turno_id) REFERENCES turno(id),
    FOREIGN KEY (classe_id) REFERENCES classe(id),

    UNIQUE (nome, curso_id, turno_id, classe_id)
);

-- 5. ALUNOS
CREATE TABLE IF NOT EXISTS aluno (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    numero_processo VARCHAR(20) NOT NULL UNIQUE,
    nome VARCHAR(150) NOT NULL,
    data_nascimento DATE NOT NULL,
    contacto VARCHAR(30),
    ativo INTEGER NOT NULL DEFAULT 1
        CHECK (ativo IN (0, 1))
);

-- 6. ASSOCIACAO ENTRE ALUNOS E TURMAS
CREATE TABLE IF NOT EXISTS aluno_turma (
    aluno_id INTEGER NOT NULL,
    turma_id INTEGER NOT NULL,

    PRIMARY KEY (aluno_id, turma_id),

    FOREIGN KEY (aluno_id) REFERENCES aluno(id),
    FOREIGN KEY (turma_id) REFERENCES turma(id)
);
CREATE TABLE IF NOT EXISTS medida (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    ocorrencia_id    INTEGER NOT NULL,
    aluno_id         INTEGER NOT NULL,
    tipo             TEXT    NOT NULL,
    descricao        TEXT    NOT NULL,
    data_aplicacao   TEXT    NOT NULL,
    prazo            TEXT    NOT NULL,
    estado           TEXT    NOT NULL DEFAULT 'PENDENTE'
                     CHECK (estado IN ('PENDENTE', 'CUMPRIDA', 'NAO_CUMPRIDA'))
                     CHECK (estado <> 'CUMPRIDA' OR data_cumprimento IS NOT NULL),
    data_cumprimento TEXT,
    coordenador_id   INTEGER NOT NULL,
    observacoes      TEXT,

    FOREIGN KEY (ocorrencia_id)  REFERENCES ocorrencia(id),
    FOREIGN KEY (aluno_id)       REFERENCES aluno(id),
    FOREIGN KEY (coordenador_id) REFERENCES utilizador(id)
);

-- 7. INTERVENIENTES (ocorrencia_id será ligado à tabela ocorrencia na integração do módulo)
CREATE TABLE IF NOT EXISTS interveniente (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    ocorrencia_id INTEGER NOT NULL CHECK (ocorrencia_id > 0),
    nome VARCHAR(150) NOT NULL,
    tipo VARCHAR(20) NOT NULL CHECK (tipo IN ('testemunha', 'professor', 'funcionário')),
    observacao VARCHAR(1000)
);

CREATE INDEX IF NOT EXISTS idx_interveniente_ocorrencia ON interveniente(ocorrencia_id);
<<<<<<< HEAD
=======

    FOREIGN KEY (ocorrencia_id)  REFERENCES ocorrencia(id),
    FOREIGN KEY (aluno_id)       REFERENCES aluno(id),
    FOREIGN KEY (coordenador_id) REFERENCES utilizador(id)
);
>>>>>>> 4740e33e68c75f1fdfa36f45ed3204d5945b5ea1
-- =========================================
-- DADOS INICIAIS
-- =========================================

INSERT OR IGNORE INTO turno (nome) VALUES
('Manhã'),
('Tarde'),
('Noite');

INSERT OR IGNORE INTO classe (nome) VALUES
('1.ª Classe'),
('2.ª Classe'),
('3.ª Classe'),
('4.ª Classe');
