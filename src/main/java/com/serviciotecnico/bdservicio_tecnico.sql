-- ============================================================
-- Gestión de órdenes de servicio técnico (PostgreSQL)
-- ============================================================
-- PASO 1: ejecutar APARTE, antes de conectarse a la base:
-- CREATE DATABASE bdservicio_tecnico ENCODING = 'UTF8';
--
-- PASO 2: conectado a bdservicio_tecnico, ejecutar este script.
-- ADVERTENCIA: se puede re-ejecutar, pero BORRA el schema "servicios".
-- ============================================================

SET client_encoding = 'UTF8';

DROP SCHEMA IF EXISTS servicios CASCADE;
CREATE SCHEMA servicios;

-- Clientes: cada uno puede tener 0..N órdenes
CREATE TABLE servicios.clientes (
    id_cliente INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre     VARCHAR(100) NOT NULL,
    telefono   VARCHAR(20)  NOT NULL,
    correo     VARCHAR(120) NOT NULL UNIQUE
);

-- Órdenes: cada una pertenece a exactamente un cliente
CREATE TABLE servicios.ordenes_servicio (
    id_orden      INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_cliente    INTEGER       NOT NULL
                  REFERENCES servicios.clientes (id_cliente)
                  ON UPDATE CASCADE ON DELETE RESTRICT,
    fecha_orden   DATE          NOT NULL DEFAULT CURRENT_DATE,
    tipo_servicio VARCHAR(100)  NOT NULL,
    costo         NUMERIC(10,2) NOT NULL CHECK (costo >= 0),
    estado        VARCHAR(20)   NOT NULL
                  CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada'))
);

CREATE INDEX idx_ordenes_id_cliente ON servicios.ordenes_servicio (id_cliente);

-- Datos de prueba: IDs 1..6 (Valeria Torres, id 6, SIN órdenes)
INSERT INTO servicios.clientes (nombre, telefono, correo) VALUES
    ('Carlos Mendoza',  '8812-3401', 'carlos.mendoza@example.com'),
    ('María López',     '8745-1290', 'maria.lopez@example.com'),
    ('José Ramírez',    '8663-9021', 'jose.ramirez@example.com'),
    ('Ana Gutiérrez',   '8534-7765', 'ana.gutierrez@example.com'),
    ('Luis Hernández',  '8421-5588', 'luis.hernandez@example.com'),
    ('Valeria Torres',  '8390-1122', 'valeria.torres@example.com');

INSERT INTO servicios.ordenes_servicio (id_cliente, fecha_orden, tipo_servicio, costo, estado) VALUES
    (1, '2026-08-03', 'Diagnóstico de laptop',            15.00, 'Finalizada'),
    (1, '2026-08-05', 'Cambio de disco a SSD',            85.00, 'Finalizada'),
    (1, '2026-10-12', 'Mantenimiento preventivo',         30.00, 'En proceso'),
    (1, '2026-11-20', 'Reinstalación de sistema operativo', 25.00, 'Pendiente'),
    (2, '2026-08-18', 'Reparación de fuente de poder',    45.50, 'Finalizada'),
    (2, '2026-09-22', 'Eliminación de virus',             20.00, 'Finalizada'),
    (2, '2026-11-25', 'Ampliación de memoria RAM',        60.00, 'En proceso'),
    (3, '2026-09-01', 'Revisión en garantía',              0.00, 'Finalizada'),
    (3, '2026-10-07', 'Cambio de pantalla',              120.00, 'En proceso'),
    (3, '2026-11-28', 'Diagnóstico de impresora',         12.00, 'Pendiente'),
    (4, '2026-09-15', 'Configuración de red',             40.00, 'Finalizada'),
    (4, '2026-10-30', 'Respaldo y recuperación de datos', 75.00, 'En proceso'),
    (4, '2026-11-30', 'Mantenimiento de servidor',       150.00, 'Pendiente'),
    (5, '2026-10-02', 'Limpieza interna de equipo',       18.00, 'Finalizada'),
    (5, '2026-11-10', 'Cambio de teclado',                35.75, 'Finalizada');

-- Orden 16: usa el DEFAULT de fecha_orden
INSERT INTO servicios.ordenes_servicio (id_cliente, fecha_orden, tipo_servicio, costo, estado) VALUES
    (5, DEFAULT, 'Reparación de puerto de carga', 28.00, 'Pendiente');

-- ============================================================
-- Verificación
-- ============================================================
-- Resumen por cliente (incluye clientes sin órdenes)
SELECT c.id_cliente, c.nombre,
       COUNT(o.id_orden)         AS total_ordenes,
       COALESCE(SUM(o.costo), 0) AS total_costo
FROM servicios.clientes c
LEFT JOIN servicios.ordenes_servicio o ON o.id_cliente = c.id_cliente
GROUP BY c.id_cliente, c.nombre
ORDER BY c.id_cliente;

-- Vista previa del reporte general
SELECT o.id_orden, o.fecha_orden, c.nombre, o.tipo_servicio, o.estado, o.costo
FROM servicios.ordenes_servicio o
JOIN servicios.clientes c ON c.id_cliente = o.id_cliente
ORDER BY o.fecha_orden, o.id_orden;

-- Pruebas de restricciones: ejecutar UNA por una; todas deben FALLAR.
/*
-- UNIQUE (correo repetido)
INSERT INTO servicios.clientes (nombre, telefono, correo)
VALUES ('Duplicado', '0000-0000', 'carlos.mendoza@example.com');

-- FK (cliente inexistente)
INSERT INTO servicios.ordenes_servicio (id_cliente, tipo_servicio, costo, estado)
VALUES (999, 'Prueba', 10, 'Pendiente');

-- CHECK costo negativo
INSERT INTO servicios.ordenes_servicio (id_cliente, tipo_servicio, costo, estado)
VALUES (1, 'Prueba', -1, 'Pendiente');

-- CHECK estado inválido
INSERT INTO servicios.ordenes_servicio (id_cliente, tipo_servicio, costo, estado)
VALUES (1, 'Prueba', 10, 'Cancelada');
*/
