-- =====================================================================
-- Museo - Modalidades de visita - Base de datos (MySQL 8)
-- Crea la base de datos museo, sus tablas y los datos iniciales.
-- Ejecuta el script completo (en MySQL Workbench: rayo de "Execute").
-- =====================================================================

DROP DATABASE IF EXISTS museo;
CREATE DATABASE museo CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE museo;

-- Catálogo de tipos de visita.
-- El id_tipo permite reconstruir la subclase correcta al leer:
--   1 = Escolar, 2 = Público General.
CREATE TABLE tipo_visita (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_tipo_visita PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_visita_descripcion UNIQUE (descripcion)
);

-- Modalidades de visita registradas.
-- id, codigo y nombre son los atributos comunes (clase Visita).
-- visitantes es el atributo propio de Escolar y de PublicoGeneral;
-- como ambos subtipos tienen el mismo dato, se guarda en una sola columna.
CREATE TABLE visita (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    id_tipo     INT          NOT NULL,
    codigo      VARCHAR(20)  NOT NULL,
    nombre      VARCHAR(80)  NOT NULL,
    visitantes  INT          NOT NULL,
    CONSTRAINT pk_visita PRIMARY KEY (id),
    CONSTRAINT fk_visita_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_visita (id_tipo),
    CONSTRAINT uq_visita_codigo UNIQUE (codigo),
    CONSTRAINT ck_visita_codigo CHECK (codigo <> ''),
    CONSTRAINT ck_visita_nombre CHECK (nombre <> ''),
    CONSTRAINT ck_visita_visitantes CHECK (visitantes > 0)
);

-- Datos iniciales
INSERT INTO tipo_visita (id_tipo, descripcion) VALUES (1, 'Escolar');
INSERT INTO tipo_visita (id_tipo, descripcion) VALUES (2, 'Público General');

-- Datos de ejemplo del enunciado (20 visitantes cada uno):
--   A-01 Escolar         -> 20 / 15 = 1 y sobran 5 -> 2 guías
--   B-02 Público General -> 20 / 25 = 0 y sobran 20 -> 1 guía
INSERT INTO visita (id_tipo, codigo, nombre, visitantes) VALUES (1, 'A-01', 'Ejemplo A', 20);
INSERT INTO visita (id_tipo, codigo, nombre, visitantes) VALUES (2, 'B-02', 'Ejemplo B', 20);

-- Para revisar los datos después de usar la aplicación:
SELECT v.id, v.codigo, v.nombre, t.descripcion AS tipo, v.visitantes
FROM visita v
JOIN tipo_visita t ON t.id_tipo = v.id_tipo
ORDER BY v.id;
