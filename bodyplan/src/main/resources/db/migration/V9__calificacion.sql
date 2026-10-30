CREATE TABLE calificacion_coach (
  id_calificacion BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  id_cliente BIGINT NOT NULL,
  id_coach BIGINT NOT NULL,
  puntaje TINYINT NOT NULL,
  comentario VARCHAR(255) NULL,
  fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_calif_cliente FOREIGN KEY (id_cliente)
    REFERENCES usuario(id_usuario) ON DELETE RESTRICT,
  CONSTRAINT fk_calif_coach FOREIGN KEY (id_coach)
    REFERENCES usuario(id_usuario) ON DELETE RESTRICT,
  CONSTRAINT ck_calif_puntaje CHECK (puntaje BETWEEN 1 AND 5),
  INDEX ix_calif_coach (id_coach),
  INDEX ix_calif_cliente_fecha (id_cliente, fecha)
) ENGINE=InnoDB;