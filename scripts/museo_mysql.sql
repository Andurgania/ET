DROP DATABASE IF EXISTS museo;
CREATE DATABASE museo CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE museo;

CREATE TABLE tipo_visita (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_tipo_visita PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_visita_descripcion UNIQUE (descripcion)
);

CREATE TABLE visita (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    id_tipo     INT          NOT NULL,
    codigo      VARCHAR(20)  NOT NULL,
    nombre      VARCHAR(80)  NOT NULL,
    visitantes  INT          NOT NULL,
    CONSTRAINT pk_visita PRIMARY KEY (id),
    CONSTRAINT fk_visita_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_visita (id_tipo),
    CONSTRAINT uq_visita_codigo UNIQUE (codigo),
    CONSTRAINT ck_visita_visitantes CHECK (visitantes > 0)
);

INSERT INTO tipo_visita (id_tipo, descripcion) VALUES (1, 'Escolar');
INSERT INTO tipo_visita (id_tipo, descripcion) VALUES (2, 'Público General');

INSERT INTO visita (id_tipo, codigo, nombre, visitantes) VALUES (1, 'A-01', 'Ejemplo A', 20);
INSERT INTO visita (id_tipo, codigo, nombre, visitantes) VALUES (2, 'B-02', 'Ejemplo B', 20);

SELECT id, id_tipo, codigo, nombre, visitantes FROM visita ORDER BY id;
