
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
    numero_matricula VARCHAR(30) NOT NULL UNIQUE,
    nome_completo VARCHAR(150) NOT NULL,
    data_nascimento DATE,
    sexo VARCHAR(20),
    email VARCHAR(120),
    telefone VARCHAR(30),
    endereco VARCHAR(200),
    estado VARCHAR(20) DEFAULT 'Ativo'
);

-- 6. ASSOCIACAO ENTRE ALUNOS E TURMAS
CREATE TABLE IF NOT EXISTS aluno_turma (
    aluno_id INTEGER NOT NULL,
    turma_id INTEGER NOT NULL,

    PRIMARY KEY (aluno_id, turma_id),

    FOREIGN KEY (aluno_id) REFERENCES aluno(id),
    FOREIGN KEY (turma_id) REFERENCES turma(id)
);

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
