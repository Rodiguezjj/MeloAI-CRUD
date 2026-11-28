-- Base de datos del módulo de proyectos de MeloAI
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS meloai
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE meloai;

CREATE TABLE IF NOT EXISTS proyectos (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(80)  NOT NULL,
    bpm             INT          NOT NULL DEFAULT 120,
    compases        INT          NOT NULL DEFAULT 8,
    estado          VARCHAR(20)  NOT NULL DEFAULT 'borrador',
    usuario_email   VARCHAR(120) NOT NULL,
    fecha_creacion  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_proyectos_bpm      CHECK (bpm BETWEEN 20 AND 300),
    CONSTRAINT chk_proyectos_compases CHECK (compases BETWEEN 1 AND 64),
    CONSTRAINT chk_proyectos_estado   CHECK (estado IN ('borrador', 'en_progreso', 'finalizado'))
);

-- Datos de ejemplo
INSERT INTO proyectos (nombre, bpm, compases, estado, usuario_email) VALUES
    ('Mi primera melodía', 96, 8, 'borrador', 'valentina@mail.com'),
    ('Balada en Do mayor', 72, 16, 'en_progreso', 'valentina@mail.com');
