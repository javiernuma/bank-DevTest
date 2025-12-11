-- ============================================
-- Script de Base de Datos - Microservicios
-- Cliente-Service Database: clientedb
-- Cuenta-Service Database: cuentadb
-- ============================================

-- ============================================
-- DATABASE: clientedb (Cliente Service)
-- ============================================

-- Tabla Persona (Base para Cliente)
CREATE TABLE IF NOT EXISTS persona (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    genero VARCHAR(20),
    edad INTEGER,
    identificacion VARCHAR(50) UNIQUE NOT NULL,
    direccion VARCHAR(500),
    telefono VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla Cliente (Hereda de Persona)
CREATE TABLE IF NOT EXISTS cliente (
    id BIGSERIAL PRIMARY KEY,
    cliente_id VARCHAR(50) UNIQUE NOT NULL,
    contrasena VARCHAR(255) NOT NULL,
    estado BOOLEAN DEFAULT TRUE,
    persona_id BIGINT UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_persona FOREIGN KEY (persona_id) REFERENCES persona(id) ON DELETE CASCADE
);

-- Indices para mejorar rendimiento
CREATE INDEX idx_persona_identificacion ON persona(identificacion);
CREATE INDEX idx_cliente_cliente_id ON cliente(cliente_id);
CREATE INDEX idx_cliente_estado ON cliente(estado);

-- ============================================
-- DATABASE: cuentadb (Cuenta Service)
-- ============================================

-- Tabla Cuenta
CREATE TABLE IF NOT EXISTS cuenta (
    id BIGSERIAL PRIMARY KEY,
    numero_cuenta VARCHAR(50) UNIQUE NOT NULL,
    tipo_cuenta VARCHAR(20) NOT NULL CHECK (tipo_cuenta IN ('Ahorros', 'Corriente')),
    saldo_inicial DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    saldo_actual DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    estado BOOLEAN DEFAULT TRUE,
    cliente_id VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla Movimientos
CREATE TABLE IF NOT EXISTS movimiento (
    id BIGSERIAL PRIMARY KEY,
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tipo_movimiento VARCHAR(20) NOT NULL CHECK (tipo_movimiento IN ('Deposito', 'Retiro')),
    valor DECIMAL(15, 2) NOT NULL,
    saldo DECIMAL(15, 2) NOT NULL,
    cuenta_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cuenta FOREIGN KEY (cuenta_id) REFERENCES cuenta(id) ON DELETE CASCADE
);

-- Indices para mejorar rendimiento
CREATE INDEX idx_cuenta_numero ON cuenta(numero_cuenta);
CREATE INDEX idx_cuenta_cliente_id ON cuenta(cliente_id);
CREATE INDEX idx_cuenta_estado ON cuenta(estado);
CREATE INDEX idx_movimiento_fecha ON movimiento(fecha);
CREATE INDEX idx_movimiento_cuenta_id ON movimiento(cuenta_id);

-- ============================================
-- DATOS DE PRUEBA
-- ============================================

-- Insertar Personas
INSERT INTO persona (nombre, genero, edad, identificacion, direccion, telefono) VALUES
    ('Jose Lema', 'Masculino', 35, '1234567890', 'Otavalo sn y principal', '098254785'),
    ('Marianela Montalvo', 'Femenino', 28, '0987654321', 'Amazonas y NNUU', '097548965'),
    ('Juan Osorio', 'Masculino', 42, '1122334455', '13 junio y Equinoccial', '098874587');

-- Insertar Clientes (contrasenas encriptadas con BCrypt)
-- Contrasenas: 1234, 5678, 1245
INSERT INTO cliente (cliente_id, contrasena, estado, persona_id) VALUES
    ('CLI001', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, 1),
    ('CLI002', '$2a$10$DOwnh/sC.sPEhKZiUp9Mm.U8jgrOJkDvhzJj4HkqaJSHpfJpWWsKi', TRUE, 2),
    ('CLI003', '$2a$10$8g5zUHI0A1JhFzXw8bPfqubZP5RzHGvvF3P4HW9QTZLQQQxJ0Nfli', TRUE, 3);

-- Insertar Cuentas
INSERT INTO cuenta (numero_cuenta, tipo_cuenta, saldo_inicial, saldo_actual, estado, cliente_id) VALUES
    ('478758', 'Ahorros', 2000.00, 2000.00, TRUE, 'CLI001'),
    ('225487', 'Corriente', 100.00, 100.00, TRUE, 'CLI002'),
    ('495878', 'Ahorros', 0.00, 0.00, TRUE, 'CLI003'),
    ('496825', 'Ahorros', 540.00, 540.00, TRUE, 'CLI002');

-- ============================================
-- FUNCIONES Y TRIGGERS
-- ============================================

-- Funcion para actualizar updated_at automaticamente
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Triggers para actualizar updated_at
CREATE TRIGGER update_persona_updated_at BEFORE UPDATE ON persona
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_cliente_updated_at BEFORE UPDATE ON cliente
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_cuenta_updated_at BEFORE UPDATE ON cuenta
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ============================================
-- CONSULTAS UTILES PARA VERIFICACION
-- ============================================

-- Verificar Clientes con sus Personas
-- SELECT c.cliente_id, p.nombre, p.identificacion, c.estado
-- FROM cliente c
-- INNER JOIN persona p ON c.persona_id = p.id;

-- Verificar Cuentas con Saldos
-- SELECT numero_cuenta, tipo_cuenta, saldo_inicial, saldo_actual, estado, cliente_id
-- FROM cuenta;

-- Verificar Movimientos de una Cuenta
-- SELECT m.fecha, m.tipo_movimiento, m.valor, m.saldo, c.numero_cuenta
-- FROM movimiento m
-- INNER JOIN cuenta c ON m.cuenta_id = c.id
-- ORDER BY m.fecha DESC;