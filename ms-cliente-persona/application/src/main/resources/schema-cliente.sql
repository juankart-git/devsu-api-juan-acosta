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


