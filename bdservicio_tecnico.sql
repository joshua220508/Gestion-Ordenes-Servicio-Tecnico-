CREATE DATABASE bdservicio_tecnico
    ENCODING = 'UTF8';

	-- =============================================================================
-- PRÁCTICA INTEGRADORA: Gestión de órdenes de servicio técnico
-- Base de datos: bdservicio_tecnico
-- Schema: servicios
-- Motor: PostgreSQL
-- =============================================================================

-- 1. Creación del schema
CREATE SCHEMA IF NOT EXISTS servicios;

-- 2. Tabla: servicios.clientes
-- Nota: GENERATED ALWAYS AS IDENTITY es el estándar SQL moderno en PostgreSQL
-- equivalente a autoincremental manteniendo el tipo estricto INTEGER.
CREATE TABLE servicios.clientes (
    id_cliente INTEGER GENERATED ALWAYS AS IDENTITY,
    nombre     VARCHAR(100) NOT NULL,
    telefono   VARCHAR(20)  NOT NULL,
    correo     VARCHAR(120) NOT NULL,

    CONSTRAINT pk_clientes        PRIMARY KEY (id_cliente),
    CONSTRAINT uq_clientes_correo UNIQUE (correo)
);

-- 3. Tabla: servicios.ordenes_servicio
CREATE TABLE servicios.ordenes_servicio (
    id_orden      INTEGER       GENERATED ALWAYS AS IDENTITY,
    id_cliente    INTEGER       NOT NULL,
    fecha_orden   DATE          NOT NULL DEFAULT CURRENT_DATE,
    tipo_servicio VARCHAR(100)  NOT NULL,
    costo         NUMERIC(10,2) NOT NULL,
    estado        VARCHAR(20)   NOT NULL,

    CONSTRAINT pk_ordenes_servicio    PRIMARY KEY (id_orden),
    CONSTRAINT fk_ordenes_cliente     FOREIGN KEY (id_cliente)
        REFERENCES servicios.clientes (id_cliente)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_ordenes_costo      CHECK (costo >= 0),
    CONSTRAINT chk_ordenes_estado     CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada'))
);

-- Índice en la FK para optimizar los JOIN y el filtro por P_ID_CLIENTE en JasperReports
CREATE INDEX idx_ordenes_id_cliente ON servicios.ordenes_servicio (id_cliente);

-- =============================================================================
-- 4. DATOS DE PRUEBA
-- Requisito: mínimo 5 clientes, 15 órdenes y al menos 1 cliente sin órdenes.
-- Aquí insertamos 6 clientes (el cliente #6 queda sin órdenes) y 16 órdenes.
-- =============================================================================

INSERT INTO servicios.clientes (nombre, telefono, correo) VALUES
('Carlos Mendoza',   '8811-2233', 'carlos.mendoza@correo.com'),    -- id_cliente = 1
('Laura Fernández',  '8822-3344', 'laura.fernandez@correo.com'),   -- id_cliente = 2
('Andrés Morales',   '8833-4455', 'andres.morales@correo.com'),    -- id_cliente = 3
('Sofía Ramírez',    '8844-5566', 'sofia.ramirez@correo.com'),     -- id_cliente = 4
('Roberto Castillo', '8855-6677', 'roberto.castillo@correo.com'),  -- id_cliente = 5
('Valeria Torres',   '8866-7788', 'valeria.torres@correo.com');    -- id_cliente = 6 (Sin órdenes)

INSERT INTO servicios.ordenes_servicio (id_cliente, fecha_orden, tipo_servicio, costo, estado) VALUES
-- Cliente 1: Carlos Mendoza (4 órdenes)
(1, '2026-01-10', 'Mantenimiento preventivo de laptop',        35.00,  'Finalizada'),
(1, '2026-02-04', 'Cambio de disco duro a SSD 512GB',          95.50,  'Finalizada'),
(1, '2026-03-18', 'Reinstalación de sistema operativo',        40.00,  'En proceso'),
(1, DEFAULT,      'Limpieza interna y cambio de pasta térmica', 30.00, 'Pendiente'),

-- Cliente 2: Laura Fernández (4 órdenes)
(2, '2026-01-15', 'Diagnóstico de placa madre',                25.00,  'Finalizada'),
(2, '2026-02-12', 'Reparación de bisagras de portátil',        60.00,  'Finalizada'),
(2, '2026-03-05', 'Eliminación de malware y respaldo',         45.00,  'En proceso'),
(2, '2026-03-22', 'Ampliación de memoria RAM 16GB',            75.00,  'Pendiente'),

-- Cliente 3: Andrés Morales (3 órdenes - incluye costo 0.00 para validar CHECK >= 0)
(3, '2026-01-20', 'Diagnóstico por garantía',                   0.00,  'Finalizada'),
(3, '2026-02-25', 'Cambio de pantalla LED 15.6"',             140.00,  'Finalizada'),
(3, '2026-03-19', 'Reparación de puerto de carga USB-C',       55.00,  'En proceso'),

-- Cliente 4: Sofía Ramírez (3 órdenes)
(4, '2026-02-01', 'Configuración de red doméstica y router',   50.00,  'Finalizada'),
(4, '2026-03-10', 'Recuperación de datos en disco externo',   120.00,  'En proceso'),
(4, '2026-03-25', 'Instalación de suite ofimática y drivers',  25.00,  'Pendiente'),

-- Cliente 5: Roberto Castillo (2 órdenes)
(5, '2026-01-28', 'Reemplazo de fuente de poder 650W',         85.00,  'Finalizada'),
(5, '2026-03-14', 'Mantenimiento correctivo PC de escritorio', 65.00,  'Finalizada');

-- Nota: Cliente 6 (Valeria Torres) no tiene órdenes registradas intencionalmente.

-- =============================================================================
-- 5. CONSULTAS DE VERIFICACIÓN (Ejecuta esto para validar antes de pasar a Java)
-- =============================================================================

-- A) Conteo de órdenes y monto acumulado por cliente (debe mostrar a Valeria con 0)
SELECT
    c.id_cliente,
    c.nombre,
    COUNT(o.id_orden)           AS total_ordenes,
    COALESCE(SUM(o.costo), 0)   AS total_costo
FROM servicios.clientes c
LEFT JOIN servicios.ordenes_servicio o ON c.id_cliente = o.id_cliente
GROUP BY c.id_cliente, c.nombre
ORDER BY c.id_cliente;

-- B) Vista previa exacta de la consulta que usaremos en el Reporte 1 (General)
SELECT
    o.id_orden,
    c.nombre AS nombre_cliente,
    o.fecha_orden,
    o.tipo_servicio,
    o.costo,
    o.estado
FROM servicios.ordenes_servicio o
INNER JOIN servicios.clientes c ON o.id_cliente = c.id_cliente
ORDER BY o.fecha_orden ASC, o.id_orden ASC;