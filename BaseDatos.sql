CREATE TABLE IF NOT EXISTS clientes (
    id BIGSERIAL PRIMARY KEY,
    cliente_id VARCHAR(64) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    genero VARCHAR(20) NOT NULL,
    edad INTEGER NOT NULL,
    identificacion VARCHAR(32) NOT NULL UNIQUE,
    direccion VARCHAR(200) NOT NULL,
    telefono VARCHAR(30) NOT NULL,
    contrasena_hash VARCHAR(120) NOT NULL,
    estado BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS clientes_mirror (
    id BIGSERIAL PRIMARY KEY,
    cliente_id VARCHAR(64) NOT NULL UNIQUE,
    nombre VARCHAR(150),
    estado BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS cuentas (
    id BIGSERIAL PRIMARY KEY,
    numero_cuenta VARCHAR(32) NOT NULL UNIQUE,
    tipo_cuenta VARCHAR(20) NOT NULL,
    saldo_inicial NUMERIC(18,2) NOT NULL,
    saldo_disponible NUMERIC(18,2) NOT NULL,
    estado BOOLEAN NOT NULL,
    cliente_id VARCHAR(64) NOT NULL
);

CREATE TABLE IF NOT EXISTS movimientos (
    id BIGSERIAL PRIMARY KEY,
    fecha TIMESTAMP NOT NULL,
    tipo_movimiento VARCHAR(20) NOT NULL,
    valor NUMERIC(18,2) NOT NULL,
    saldo NUMERIC(18,2) NOT NULL,
    numero_cuenta VARCHAR(32) NOT NULL,
    CONSTRAINT fk_movimientos_cuenta_numero FOREIGN KEY (numero_cuenta) REFERENCES cuentas(numero_cuenta)
);

