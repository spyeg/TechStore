-- ==============================================
-- TECHSTORE - BASE DE DATOS COMPLETA
-- ==============================================

DROP DATABASE IF EXISTS techstore;
CREATE DATABASE techstore;
USE techstore;

-- ==============================================
-- TABLA usuarios
-- ==============================================
CREATE TABLE IF NOT EXISTS usuarios (
    dni VARCHAR(20) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    edad INT NOT NULL CHECK (edad >= 18 AND edad <= 120),
    telefono VARCHAR(20) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    nacionalidad VARCHAR(50),
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    activo BOOLEAN DEFAULT TRUE,
    PRIMARY KEY (dni),
    INDEX idx_usuario_email (email),
    INDEX idx_usuario_nombre (nombre)
);

-- ==============================================
-- TABLA cliente
-- ==============================================
CREATE TABLE IF NOT EXISTS cliente (
    dni VARCHAR(20) NOT NULL,
    direccion VARCHAR(255) NOT NULL,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (dni),
    FOREIGN KEY (dni) REFERENCES usuarios(dni) ON DELETE CASCADE
);

-- ==============================================
-- TABLA producto
-- ==============================================
CREATE TABLE IF NOT EXISTS producto (
    id_producto INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(500),
    precio_compra DECIMAL(10,2) NOT NULL CHECK (precio_compra >= 0),
    precio_alquiler DECIMAL(10,2) NOT NULL CHECK (precio_alquiler >= 0),
    stock INT NOT NULL CHECK (stock >= 0),
    stock_minimo INT DEFAULT 5,
    categoria VARCHAR(50),
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    activo BOOLEAN DEFAULT TRUE,
    INDEX idx_producto_nombre (nombre),
    INDEX idx_producto_categoria (categoria)
);

-- ==============================================
-- TABLA pedido
-- ==============================================
CREATE TABLE IF NOT EXISTS pedido (
    id_pedido INT AUTO_INCREMENT PRIMARY KEY,
    dni_cliente VARCHAR(20) NOT NULL,
    fecha DATE NOT NULL,
    total DECIMAL(10,2) DEFAULT 0 CHECK (total >= 0),
    estado ENUM('PENDIENTE', 'CONFIRMADO', 'ENVIADO', 'ENTREGADO', 'CANCELADO') DEFAULT 'PENDIENTE',
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (dni_cliente) REFERENCES cliente(dni),
    INDEX idx_pedido_fecha (fecha),
    INDEX idx_pedido_estado (estado)
);

-- ==============================================
-- TABLA detalle_pedido
-- ==============================================
CREATE TABLE IF NOT EXISTS detalle_pedido (
    id_detalle INT AUTO_INCREMENT PRIMARY KEY,
    id_pedido INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad > 0),
    precio_unitario DECIMAL(10,2) NOT NULL CHECK (precio_unitario >= 0),
    FOREIGN KEY (id_pedido) REFERENCES pedido(id_pedido) ON DELETE CASCADE,
    FOREIGN KEY (id_producto) REFERENCES producto(id_producto),
    INDEX idx_detalle_pedido (id_pedido)
);

-- ==============================================
-- TABLA alquiler
-- ==============================================
CREATE TABLE IF NOT EXISTS alquiler (
    id_alquiler INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario VARCHAR(20) NOT NULL,
    id_producto INT NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    precio DECIMAL(10,2) NOT NULL CHECK (precio >= 0),
    estado ENUM('PENDIENTE', 'ACTIVO', 'FINALIZADO', 'CANCELADO') DEFAULT 'PENDIENTE',
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(dni),
    FOREIGN KEY (id_producto) REFERENCES producto(id_producto),
    INDEX idx_alquiler_fechas (fecha_inicio, fecha_fin),
    INDEX idx_alquiler_estado (estado),
    CONSTRAINT chk_fechas_alquiler CHECK (fecha_fin > fecha_inicio)
);

-- ==============================================
-- TABLA reparacion
-- ==============================================
CREATE TABLE IF NOT EXISTS reparacion (
    id_reparacion INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario VARCHAR(20) NOT NULL,
    id_producto INT NOT NULL,
    fecha_solicitud DATE NOT NULL,
    fecha_entrega DATE,
    estado ENUM('PENDIENTE', 'EN_REVISION', 'REPARANDO', 'FINALIZADA', 'CANCELADA') DEFAULT 'PENDIENTE',
    descripcion_problema VARCHAR(500) NOT NULL,
    diagnostico VARCHAR(500),
    coste DECIMAL(10,2) NOT NULL CHECK (coste >= 0),
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(dni),
    FOREIGN KEY (id_producto) REFERENCES producto(id_producto),
    INDEX idx_reparacion_estado (estado),
    INDEX idx_reparacion_fecha (fecha_solicitud)
);

-- ==============================================
-- TABLA notificacion
-- ==============================================
CREATE TABLE IF NOT EXISTS notificacion (
    id_notificacion INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario VARCHAR(20) NOT NULL,
    mensaje VARCHAR(500) NOT NULL,
    fecha DATETIME NOT NULL,
    tipo ENUM('INFO', 'ALERTA', 'ERROR', 'EXITO') DEFAULT 'INFO',
    leida BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(dni),
    INDEX idx_notificacion_usuario (id_usuario),
    INDEX idx_notificacion_fecha (fecha)
);

-- ==============================================
-- VISTAS PARA CONSULTAS RÁPIDAS
-- ==============================================

CREATE OR REPLACE VIEW v_productos_completo AS
SELECT p.*, 
       CASE 
           WHEN p.stock <= p.stock_minimo THEN 'STOCK BAJO'
           WHEN p.stock = 0 THEN 'AGOTADO'
           ELSE 'DISPONIBLE'
       END as estado_stock
FROM producto p
WHERE p.activo = TRUE;

CREATE OR REPLACE VIEW v_alquileres_detalle AS
SELECT a.id_alquiler, u.nombre as cliente, u.telefono, u.email,
       p.nombre as producto, a.fecha_inicio, a.fecha_fin, 
       a.precio, a.estado,
       DATEDIFF(a.fecha_fin, CURDATE()) as dias_restantes,
       CASE 
           WHEN a.estado = 'ACTIVO' AND a.fecha_fin < CURDATE() THEN 'VENCIDO'
           WHEN a.estado = 'ACTIVO' AND a.fecha_fin >= CURDATE() THEN 'VIGENTE'
           ELSE a.estado
       END as estado_real
FROM alquiler a
JOIN usuarios u ON a.id_usuario = u.dni
JOIN producto p ON a.id_producto = p.id_producto
ORDER BY a.fecha_inicio DESC;

CREATE OR REPLACE VIEW v_reparaciones_detalle AS
SELECT r.id_reparacion, u.nombre as cliente, u.telefono, u.email,
       p.nombre as producto, r.fecha_solicitud, r.estado, 
       r.descripcion_problema, r.coste,
       DATEDIFF(CURDATE(), r.fecha_solicitud) as dias_en_proceso
FROM reparacion r
JOIN usuarios u ON r.id_usuario = u.dni
JOIN producto p ON r.id_producto = p.id_producto
ORDER BY r.fecha_solicitud DESC;

CREATE OR REPLACE VIEW v_pedidos_detalle AS
SELECT p.id_pedido, u.nombre as cliente, u.telefono, u.email,
       p.fecha, p.total, p.estado
FROM pedido p
JOIN cliente c ON p.dni_cliente = c.dni
JOIN usuarios u ON c.dni = u.dni
ORDER BY p.fecha DESC;

-- ==============================================
-- TRIGGERS
-- ==============================================

DELIMITER $$

DROP TRIGGER IF EXISTS trg_before_detalle_insert$$
CREATE TRIGGER trg_before_detalle_insert
BEFORE INSERT ON detalle_pedido
FOR EACH ROW
BEGIN
    DECLARE stock_actual INT;
    DECLARE producto_activo BOOLEAN;
    
    SELECT stock, activo INTO stock_actual, producto_activo 
    FROM producto WHERE id_producto = NEW.id_producto;
    
    IF stock_actual IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Producto no encontrado';
    END IF;
    
    IF producto_activo = FALSE THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Producto no disponible (inactivo)';
    END IF;
    
    IF stock_actual < NEW.cantidad THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Stock insuficiente';
    END IF;
END$$

DROP TRIGGER IF EXISTS trg_after_detalle_insert$$
CREATE TRIGGER trg_after_detalle_insert
AFTER INSERT ON detalle_pedido
FOR EACH ROW
BEGIN
    UPDATE producto
    SET stock = stock - NEW.cantidad
    WHERE id_producto = NEW.id_producto;
    
    UPDATE pedido
    SET total = (
        SELECT IFNULL(SUM(cantidad * precio_unitario), 0)
        FROM detalle_pedido
        WHERE id_pedido = NEW.id_pedido
    )
    WHERE id_pedido = NEW.id_pedido;
END$$

DROP TRIGGER IF EXISTS trg_after_update_stock$$
CREATE TRIGGER trg_after_update_stock
AFTER UPDATE ON producto
FOR EACH ROW
BEGIN
    IF NEW.stock < NEW.stock_minimo AND NEW.stock >= 0 THEN
        INSERT INTO notificacion(id_usuario, mensaje, fecha, tipo)
        VALUES ('admin', CONCAT('Stock bajo: ', NEW.nombre, ' (', NEW.stock, ' unidades)'), NOW(), 'ALERTA');
    END IF;
END$$

DELIMITER ;

-- ==============================================
-- PROCEDIMIENTOS ALMACENADOS
-- ==============================================

DELIMITER $$

DROP PROCEDURE IF EXISTS sp_crear_pedido$$
CREATE PROCEDURE sp_crear_pedido(
    IN p_dni_cliente VARCHAR(20),
    OUT p_id_pedido INT,
    OUT p_mensaje VARCHAR(255)
)
BEGIN
    DECLARE v_cliente_existe INT;
    
    SELECT COUNT(*) INTO v_cliente_existe FROM cliente WHERE dni = p_dni_cliente;
    
    IF v_cliente_existe = 0 THEN
        SET p_mensaje = 'Cliente no encontrado';
        SET p_id_pedido = -1;
    ELSE
        INSERT INTO pedido(dni_cliente, fecha, estado)
        VALUES(p_dni_cliente, CURDATE(), 'PENDIENTE');
        SET p_id_pedido = LAST_INSERT_ID();
        SET p_mensaje = 'Pedido creado exitosamente';
    END IF;
END$$

DROP PROCEDURE IF EXISTS sp_registrar_alquiler$$
CREATE PROCEDURE sp_registrar_alquiler(
    IN p_dni VARCHAR(20),
    IN p_id_producto INT,
    IN p_fecha_inicio DATE,
    IN p_fecha_fin DATE,
    OUT p_id_alquiler INT,
    OUT p_precio DECIMAL(10,2),
    OUT p_mensaje VARCHAR(255)
)
BEGIN
    DECLARE v_precio_alquiler DECIMAL(10,2);
    DECLARE v_usuario_existe INT;
    DECLARE v_producto_existe INT;
    
    SELECT COUNT(*) INTO v_usuario_existe FROM usuarios WHERE dni = p_dni AND activo = TRUE;
    SELECT COUNT(*) INTO v_producto_existe FROM producto WHERE id_producto = p_id_producto AND activo = TRUE;
    
    IF v_usuario_existe = 0 THEN
        SET p_mensaje = 'Usuario no encontrado o inactivo';
        SET p_id_alquiler = -1;
        SET p_precio = 0;
    ELSEIF v_producto_existe = 0 THEN
        SET p_mensaje = 'Producto no encontrado o inactivo';
        SET p_id_alquiler = -1;
        SET p_precio = 0;
    ELSE
        SELECT precio_alquiler INTO v_precio_alquiler 
        FROM producto WHERE id_producto = p_id_producto;
        
        INSERT INTO alquiler(id_usuario, id_producto, fecha_inicio, fecha_fin, precio, estado)
        VALUES(p_dni, p_id_producto, p_fecha_inicio, p_fecha_fin, v_precio_alquiler, 'PENDIENTE');
        
        SET p_id_alquiler = LAST_INSERT_ID();
        SET p_precio = v_precio_alquiler;
        SET p_mensaje = 'Alquiler registrado exitosamente';
    END IF;
END$$

DELIMITER ;

-- ==============================================
-- DATOS DE PRUEBA
-- ==============================================

INSERT INTO usuarios (dni, nombre, password, edad, telefono, email, nacionalidad) 
VALUES ('12345678A', 'Admin', 'admin123', 30, '600000000', 'admin@techstore.com', 'Española')
ON DUPLICATE KEY UPDATE nombre = nombre;

INSERT INTO producto (nombre, descripcion, precio_compra, precio_alquiler, stock, stock_minimo, categoria) VALUES
('Laptop Gaming', 'Laptop de alta gama para gaming', 1200.00, 50.00, 10, 3, 'Computadoras'),
('Smartphone X', 'Teléfono inteligente última generación', 800.00, 30.00, 15, 5, 'Teléfonos'),
('Tablet Pro', 'Tablet profesional', 500.00, 20.00, 8, 2, 'Tablets'),
('Auriculares Bluetooth', 'Auriculares inalámbricos', 80.00, 5.00, 25, 5, 'Accesorios'),
('Monitor 4K', 'Monitor 27 pulgadas 4K', 350.00, 15.00, 12, 3, 'Monitores')
ON DUPLICATE KEY UPDATE nombre = nombre;