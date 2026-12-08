-- =====================================================================
-- Pastelería Galdi SpA - Base de datos
-- =====================================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS galdi_track;
CREATE DATABASE galdi_track CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE galdi_track;

-- Catálogo de tipos
CREATE TABLE tipo_pedido (
                             id_tipo      INT          NOT NULL,
                             descripcion  VARCHAR(30)  NOT NULL,
                             CONSTRAINT pk_tipo_pedido PRIMARY KEY (id_tipo),
                             CONSTRAINT uq_tipo_pedido_descripcion UNIQUE (descripcion)
);

-- Entidad relacionada: un cliente puede tener varios pedidos
CREATE TABLE cliente (
                         rut             VARCHAR(10)  NOT NULL,
                         nombre_completo VARCHAR(100) NOT NULL,
                         telefono        CHAR(9)      NOT NULL,
                         tipo_cliente    VARCHAR(12)  NOT NULL,
                         CONSTRAINT pk_cliente PRIMARY KEY (rut),
                         CONSTRAINT ck_cliente_tipo CHECK (tipo_cliente IN ('PARTICULAR', 'EMPRESA'))
);

-- Datos comunes de todos los pedido (el código es la clave: formato TOR-0000, COC-0000, CBK-0000)
CREATE TABLE pedido (
                        codigo        CHAR(8)     NOT NULL,
                        id_tipo       INT         NOT NULL,
                        fecha_entrega DATE        NOT NULL,
                        franja        VARCHAR(10) NOT NULL,
                        estado        VARCHAR(15) NOT NULL DEFAULT 'PENDIENTE',
                        rut_cliente   VARCHAR(10) NOT NULL,
                        CONSTRAINT pk_pedido PRIMARY KEY (codigo),
                        CONSTRAINT fk_pedido_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_pedido (id_tipo),
                        CONSTRAINT fk_pedido_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
                        CONSTRAINT ck_pedido_franja CHECK (franja IN ('MANANA', 'TARDE')),
                        CONSTRAINT ck_pedido_estado CHECK (estado IN ('PENDIENTE', 'EN_PREPARACION', 'LISTO', 'ENTREGADO'))
);

CREATE TABLE pedido_torta (
                              codigo_pedido CHAR(8)     NOT NULL,
                              pisos         TINYINT     NOT NULL,
                              relleno       VARCHAR(15) NOT NULL,
                              CONSTRAINT pk_torta PRIMARY KEY (codigo_pedido),
                              CONSTRAINT fk_torta_pedido FOREIGN KEY (codigo_pedido) REFERENCES pedido (codigo) ON DELETE CASCADE,
                              CONSTRAINT ck_torta_pisos CHECK (pisos BETWEEN 1 AND 5),
                              CONSTRAINT ck_torta_relleno CHECK (relleno IN ('MANJAR', 'CREMA_PASTELERA', 'CHOCOLATE', 'FRUTAS_FRESCAS'))
);

CREATE TABLE pedido_coctel (
                               codigo_pedido CHAR(8)     NOT NULL,
                               canapes       SMALLINT    NOT NULL,
                               estilo        VARCHAR(10) NOT NULL,
                               CONSTRAINT pk_coctel PRIMARY KEY (codigo_pedido),
                               CONSTRAINT fk_coctel_pedido FOREIGN KEY (codigo_pedido) REFERENCES pedido (codigo) ON DELETE CASCADE,
                               CONSTRAINT ck_coctel_canapes CHECK (canapes BETWEEN 20 AND 500),
                               CONSTRAINT ck_coctel_estilo CHECK (estilo IN ('SALADO', 'DULCE', 'MIXTO'))
);

CREATE TABLE pedido_coffee_break (
                                     codigo_pedido  CHAR(8)     NOT NULL,
                                     personas       SMALLINT    NOT NULL,
                                     nivel_servicio VARCHAR(10) NOT NULL,
                                     CONSTRAINT pk_coffee PRIMARY KEY (codigo_pedido),
                                     CONSTRAINT fk_coffee_pedido FOREIGN KEY (codigo_pedido) REFERENCES pedido (codigo) ON DELETE CASCADE,
                                     CONSTRAINT ck_coffee_personas CHECK (personas BETWEEN 10 AND 200),
                                     CONSTRAINT ck_coffee_nivel CHECK (nivel_servicio IN ('BASICO', 'EJECUTIVO', 'PREMIUM'))
);

-- Datos iniciales
INSERT INTO tipo_pedido (id_tipo, descripcion) VALUES (1, 'Torta');
INSERT INTO tipo_pedido (id_tipo, descripcion) VALUES (2, 'Cóctel');
INSERT INTO tipo_pedido (id_tipo, descripcion) VALUES (3, 'Coffee break');

-- Datos de ejemplo (RUT con dígito verificador válido)
INSERT INTO cliente VALUES
                        ('11111111-1', 'María González Rojas', '912345678', 'PARTICULAR'),
                        ('76543210-3', 'Eventos Andes SpA',    '987654321', 'EMPRESA');

INSERT INTO pedido VALUES
                       ('TOR-0001', 1, '2026-12-20', 'MANANA', 'PENDIENTE',      '11111111-1'),
                       ('COC-0001', 2, '2026-12-22', 'TARDE',  'EN_PREPARACION', '76543210-3'),
                       ('CBK-0001', 3, '2026-12-28', 'MANANA', 'PENDIENTE',      '76543210-3');

INSERT INTO pedido_torta VALUES ('TOR-0001', 3, 'FRUTAS_FRESCAS');
INSERT INTO pedido_coctel VALUES ('COC-0001', 100, 'MIXTO');
INSERT INTO pedido_coffee_break VALUES ('CBK-0001', 120, 'EJECUTIVO');