-- DDL: Sistema de Renta de Vehículos

CREATE TABLE IF NOT EXISTS empleado (
    id               BIGSERIAL PRIMARY KEY,
    nombre_completo  VARCHAR(150) NOT NULL,
    numero_empleado  VARCHAR(30)  NOT NULL UNIQUE,
    fecha_nacimiento DATE         NOT NULL,
    telefono         VARCHAR(20)  NOT NULL,
    password_hash    VARCHAR(255) NOT NULL,
    rol              VARCHAR(20)  NOT NULL DEFAULT 'EMPLOYEE'
        CHECK (rol = 'EMPLOYEE')
);

CREATE TABLE IF NOT EXISTS cliente (
    id               BIGSERIAL PRIMARY KEY,
    nombre_completo  VARCHAR(150) NOT NULL,
    direccion        VARCHAR(255) NOT NULL,
    fecha_nacimiento DATE         NOT NULL,
    telefono         VARCHAR(20)  NOT NULL
);

CREATE TABLE IF NOT EXISTS categoria (
    id            BIGSERIAL PRIMARY KEY,
    nombre        VARCHAR(50)    NOT NULL UNIQUE,
    tarifa_diaria NUMERIC(10, 2) NOT NULL CHECK (tarifa_diaria > 0)
);

CREATE TABLE IF NOT EXISTS vehiculo (
    id           BIGSERIAL PRIMARY KEY,
    marca        VARCHAR(60) NOT NULL,
    modelo       VARCHAR(60) NOT NULL,
    anio         INT         NOT NULL CHECK (anio >= 1990),
    placas       VARCHAR(20) NOT NULL UNIQUE,
    color        VARCHAR(30) NOT NULL,
    estado       VARCHAR(20) NOT NULL DEFAULT 'DISPONIBLE'
        CHECK (estado IN ('DISPONIBLE', 'RENTADO', 'FALLA_MECANICA')),
    categoria_id BIGINT      NOT NULL REFERENCES categoria(id)
);

CREATE TABLE IF NOT EXISTS renta (
    id                    BIGSERIAL PRIMARY KEY,
    cliente_id            BIGINT         NOT NULL REFERENCES cliente(id),
    vehiculo_id           BIGINT         NOT NULL REFERENCES vehiculo(id),
    empleado_id           BIGINT         NOT NULL REFERENCES empleado(id),
    fecha_inicio          DATE           NOT NULL,
    fecha_fin             DATE           NOT NULL,
    fecha_devolucion_real DATE,
    tarifa_aplicada       NUMERIC(10, 2) NOT NULL CHECK (tarifa_aplicada > 0),
    monto_total           NUMERIC(10, 2) NOT NULL CHECK (monto_total > 0),
    estado                VARCHAR(20)    NOT NULL DEFAULT 'ACTIVA'
        CHECK (estado IN ('ACTIVA', 'FINALIZADA')),
    CONSTRAINT chk_fechas_renta CHECK (fecha_fin >= fecha_inicio)
);

-- Índices para consultas de disponibilidad y reportes
CREATE INDEX IF NOT EXISTS idx_vehiculo_estado ON vehiculo(estado);
CREATE INDEX IF NOT EXISTS idx_renta_estado ON renta(estado);