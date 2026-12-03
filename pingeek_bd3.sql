CREATE DATABASE IF NOT EXISTS pingeek CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pingeek;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS movimientos_stock;
DROP TABLE IF EXISTS detalles_pedido;
DROP TABLE IF EXISTS pedidos;
DROP TABLE IF EXISTS productos;
DROP TABLE IF EXISTS categorias;
DROP TABLE IF EXISTS usuarios;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE usuarios (
  id BIGINT NOT NULL AUTO_INCREMENT,
  activo BIT(1) NOT NULL,
  clave VARCHAR(255) DEFAULT NULL,
  correo VARCHAR(255) DEFAULT NULL,
  nombre VARCHAR(255) DEFAULT NULL,
  rol VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_usuarios_correo (correo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE categorias (
  id BIGINT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE productos (
  id BIGINT NOT NULL AUTO_INCREMENT,
  activo BIT(1) NOT NULL,
  descripcion VARCHAR(500) DEFAULT NULL,
  imagen VARCHAR(255) DEFAULT NULL,
  nombre VARCHAR(255) DEFAULT NULL,
  precio INT NOT NULL,
  stock INT NOT NULL,
  categoria_id BIGINT DEFAULT NULL,
  PRIMARY KEY (id),
  KEY fk_productos_categoria (categoria_id),
  CONSTRAINT fk_productos_categoria FOREIGN KEY (categoria_id) REFERENCES categorias (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE pedidos (
  id BIGINT NOT NULL AUTO_INCREMENT,
  ciudad VARCHAR(255) DEFAULT NULL,
  direccion VARCHAR(255) DEFAULT NULL,
  envio INT NOT NULL,
  estado VARCHAR(255) DEFAULT NULL,
  fecha DATETIME(6) DEFAULT NULL,
  nombre_envio VARCHAR(255) DEFAULT NULL,
  subtotal INT NOT NULL,
  telefono VARCHAR(255) DEFAULT NULL,
  total INT NOT NULL,
  cliente_id BIGINT DEFAULT NULL,
  PRIMARY KEY (id),
  KEY fk_pedidos_cliente (cliente_id),
  CONSTRAINT fk_pedidos_cliente FOREIGN KEY (cliente_id) REFERENCES usuarios (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE detalles_pedido (
  id BIGINT NOT NULL AUTO_INCREMENT,
  cantidad INT NOT NULL,
  nombre_producto VARCHAR(255) DEFAULT NULL,
  precio_unitario INT NOT NULL,
  producto_id BIGINT DEFAULT NULL,
  pedido_id BIGINT DEFAULT NULL,
  PRIMARY KEY (id),
  KEY fk_detalles_pedido (pedido_id),
  CONSTRAINT fk_detalles_pedido FOREIGN KEY (pedido_id) REFERENCES pedidos (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE movimientos_stock (
  id BIGINT NOT NULL AUTO_INCREMENT,
  cantidad INT NOT NULL,
  fecha DATETIME(6) DEFAULT NULL,
  motivo VARCHAR(255) DEFAULT NULL,
  stock_resultante INT NOT NULL,
  tipo VARCHAR(255) DEFAULT NULL,
  usuario VARCHAR(255) DEFAULT NULL,
  producto_id BIGINT DEFAULT NULL,
  PRIMARY KEY (id),
  KEY fk_mov_producto (producto_id),
  CONSTRAINT fk_mov_producto FOREIGN KEY (producto_id) REFERENCES productos (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Usuarios de prueba (contraseña de todos: Clave1234, cifrada con BCrypt)
INSERT INTO usuarios (activo, clave, correo, nombre, rol) VALUES
(b'1', '$2b$10$abcdefghijklmnopqrstuurSpF1E2mPMojuKmqEW6W6/oXmv5.OMm', 'cliente@pingeek.com', 'Cliente Demo', 'CLIENTE'),
(b'1', '$2b$10$abcdefghijklmnopqrstuurSpF1E2mPMojuKmqEW6W6/oXmv5.OMm', 'gestor@pingeek.com', 'Gestor Demo', 'GESTOR'),
(b'1', '$2b$10$abcdefghijklmnopqrstuurSpF1E2mPMojuKmqEW6W6/oXmv5.OMm', 'inventario@pingeek.com', 'Inventario Demo', 'INVENTARIO'),
(b'1', '$2b$10$abcdefghijklmnopqrstuurSpF1E2mPMojuKmqEW6W6/oXmv5.OMm', 'despachador@pingeek.com', 'Despachador Demo', 'DESPACHADOR'),
(b'1', '$2b$10$abcdefghijklmnopqrstuurSpF1E2mPMojuKmqEW6W6/oXmv5.OMm', 'admin@pingeek.com', 'Admin Demo', 'ADMIN');

INSERT INTO categorias (nombre) VALUES ('Pines'), ('Stickers'), ('Llaveros'), ('Camisetas'), ('Figuras');

INSERT INTO productos (nombre, descripcion, precio, stock, imagen, activo, categoria_id) VALUES
('Pin Pixel','Pin Pixel: diseno propio de PinGeek, ideal para coleccionistas geek.',5000,5,'https://placehold.co/400x300/6f42c1/ffffff?text=Pin+Pixel',b'1',1),
('Pin Galactico','Pin Galactico: diseno propio de PinGeek, ideal para coleccionistas geek.',6500,8,'https://placehold.co/400x300/6f42c1/ffffff?text=Pin+Galactico',b'1',1),
('Pin Neon','Pin Neon: diseno propio de PinGeek, ideal para coleccionistas geek.',8000,11,'https://placehold.co/400x300/6f42c1/ffffff?text=Pin+Neon',b'1',1),
('Pin Retro','Pin Retro: diseno propio de PinGeek, ideal para coleccionistas geek.',9500,14,'https://placehold.co/400x300/6f42c1/ffffff?text=Pin+Retro',b'1',1),
('Pin Cosmico','Pin Cosmico: diseno propio de PinGeek, ideal para coleccionistas geek.',11000,17,'https://placehold.co/400x300/6f42c1/ffffff?text=Pin+Cosmico',b'1',1),
('Pin Dragon','Pin Dragon: diseno propio de PinGeek, ideal para coleccionistas geek.',12500,0,'https://placehold.co/400x300/6f42c1/ffffff?text=Pin+Dragon',b'1',1),
('Sticker Pixel','Sticker Pixel: diseno propio de PinGeek, ideal para coleccionistas geek.',9000,5,'https://placehold.co/400x300/6f42c1/ffffff?text=Sticker+Pixel',b'1',2),
('Sticker Galactico','Sticker Galactico: diseno propio de PinGeek, ideal para coleccionistas geek.',10500,8,'https://placehold.co/400x300/6f42c1/ffffff?text=Sticker+Galactico',b'1',2),
('Sticker Neon','Sticker Neon: diseno propio de PinGeek, ideal para coleccionistas geek.',12000,11,'https://placehold.co/400x300/6f42c1/ffffff?text=Sticker+Neon',b'1',2),
('Sticker Retro','Sticker Retro: diseno propio de PinGeek, ideal para coleccionistas geek.',13500,14,'https://placehold.co/400x300/6f42c1/ffffff?text=Sticker+Retro',b'1',2),
('Sticker Cosmico','Sticker Cosmico: diseno propio de PinGeek, ideal para coleccionistas geek.',15000,17,'https://placehold.co/400x300/6f42c1/ffffff?text=Sticker+Cosmico',b'1',2),
('Sticker Dragon','Sticker Dragon: diseno propio de PinGeek, ideal para coleccionistas geek.',16500,0,'https://placehold.co/400x300/6f42c1/ffffff?text=Sticker+Dragon',b'1',2),
('Llavero Pixel','Llavero Pixel: diseno propio de PinGeek, ideal para coleccionistas geek.',13000,5,'https://placehold.co/400x300/6f42c1/ffffff?text=Llavero+Pixel',b'1',3),
('Llavero Galactico','Llavero Galactico: diseno propio de PinGeek, ideal para coleccionistas geek.',14500,8,'https://placehold.co/400x300/6f42c1/ffffff?text=Llavero+Galactico',b'1',3),
('Llavero Neon','Llavero Neon: diseno propio de PinGeek, ideal para coleccionistas geek.',16000,11,'https://placehold.co/400x300/6f42c1/ffffff?text=Llavero+Neon',b'1',3),
('Llavero Retro','Llavero Retro: diseno propio de PinGeek, ideal para coleccionistas geek.',17500,14,'https://placehold.co/400x300/6f42c1/ffffff?text=Llavero+Retro',b'1',3),
('Llavero Cosmico','Llavero Cosmico: diseno propio de PinGeek, ideal para coleccionistas geek.',19000,17,'https://placehold.co/400x300/6f42c1/ffffff?text=Llavero+Cosmico',b'1',3),
('Llavero Dragon','Llavero Dragon: diseno propio de PinGeek, ideal para coleccionistas geek.',20500,0,'https://placehold.co/400x300/6f42c1/ffffff?text=Llavero+Dragon',b'1',3),
('Camiseta Pixel','Camiseta Pixel: diseno propio de PinGeek, ideal para coleccionistas geek.',17000,5,'https://placehold.co/400x300/6f42c1/ffffff?text=Camiseta+Pixel',b'1',4),
('Camiseta Galactico','Camiseta Galactico: diseno propio de PinGeek, ideal para coleccionistas geek.',18500,8,'https://placehold.co/400x300/6f42c1/ffffff?text=Camiseta+Galactico',b'1',4),
('Camiseta Neon','Camiseta Neon: diseno propio de PinGeek, ideal para coleccionistas geek.',20000,11,'https://placehold.co/400x300/6f42c1/ffffff?text=Camiseta+Neon',b'1',4),
('Camiseta Retro','Camiseta Retro: diseno propio de PinGeek, ideal para coleccionistas geek.',21500,14,'https://placehold.co/400x300/6f42c1/ffffff?text=Camiseta+Retro',b'1',4),
('Camiseta Cosmico','Camiseta Cosmico: diseno propio de PinGeek, ideal para coleccionistas geek.',23000,17,'https://placehold.co/400x300/6f42c1/ffffff?text=Camiseta+Cosmico',b'1',4),
('Camiseta Dragon','Camiseta Dragon: diseno propio de PinGeek, ideal para coleccionistas geek.',24500,0,'https://placehold.co/400x300/6f42c1/ffffff?text=Camiseta+Dragon',b'1',4),
('Figura Pixel','Figura Pixel: diseno propio de PinGeek, ideal para coleccionistas geek.',21000,5,'https://placehold.co/400x300/6f42c1/ffffff?text=Figura+Pixel',b'1',5),
('Figura Galactico','Figura Galactico: diseno propio de PinGeek, ideal para coleccionistas geek.',22500,8,'https://placehold.co/400x300/6f42c1/ffffff?text=Figura+Galactico',b'1',5),
('Figura Neon','Figura Neon: diseno propio de PinGeek, ideal para coleccionistas geek.',24000,11,'https://placehold.co/400x300/6f42c1/ffffff?text=Figura+Neon',b'1',5),
('Figura Retro','Figura Retro: diseno propio de PinGeek, ideal para coleccionistas geek.',25500,14,'https://placehold.co/400x300/6f42c1/ffffff?text=Figura+Retro',b'1',5),
('Figura Cosmico','Figura Cosmico: diseno propio de PinGeek, ideal para coleccionistas geek.',27000,17,'https://placehold.co/400x300/6f42c1/ffffff?text=Figura+Cosmico',b'1',5),
('Figura Dragon','Figura Dragon: diseno propio de PinGeek, ideal para coleccionistas geek.',28500,0,'https://placehold.co/400x300/6f42c1/ffffff?text=Figura+Dragon',b'1',5);