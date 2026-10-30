CREATE TABLE plan_membresia (
  id_plan BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(40) NOT NULL,
  precio DECIMAL(10,2) NOT NULL,
  dias_duracion INT NOT NULL,
  descuento_porcentaje DECIMAL(5,2) NOT NULL DEFAULT 0,
  beneficio VARCHAR(150) NULL,
  estado BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT uk_plan_nombre UNIQUE (nombre),
  CONSTRAINT ck_plan_precio CHECK (precio >= 0),
  CONSTRAINT ck_plan_dias CHECK (dias_duracion > 0),
  CONSTRAINT ck_plan_descuento CHECK (descuento_porcentaje BETWEEN 0 AND 100)
) ENGINE=InnoDB;

CREATE TABLE membresia (
  id_membresia BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  id_usuario BIGINT NOT NULL,
  id_plan BIGINT NOT NULL,
  fecha_inicio DATE NOT NULL,
  fecha_fin DATE NOT NULL,
  precio_pagado DECIMAL(10,2) NOT NULL,
  medio_pago VARCHAR(20) NOT NULL DEFAULT 'EFECTIVO',
  fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_membresia_usuario FOREIGN KEY (id_usuario)
    REFERENCES usuario(id_usuario) ON DELETE RESTRICT,
  CONSTRAINT fk_membresia_plan FOREIGN KEY (id_plan)
    REFERENCES plan_membresia(id_plan) ON DELETE RESTRICT,
  CONSTRAINT ck_membresia_fechas CHECK (fecha_fin >= fecha_inicio),
  CONSTRAINT ck_membresia_precio CHECK (precio_pagado >= 0),
  CONSTRAINT ck_membresia_medio CHECK (medio_pago IN ('EFECTIVO','TARJETA','TRANSFERENCIA','MERCADO_PAGO')),
  INDEX ix_membresia_usuario_fin (id_usuario, fecha_fin)
) ENGINE=InnoDB;

-- Planes iniciales (coinciden con los de tu prototipo)
INSERT INTO plan_membresia (nombre, precio, dias_duracion, descuento_porcentaje, beneficio) VALUES
  ('Mensual', 120.00, 30, 0, NULL),
  ('Trimestral', 320.00, 90, 10, '1 evaluación física gratis'),
  ('Anual', 1100.00, 365, 20, 'Evaluación nutricional y polo de regalo');