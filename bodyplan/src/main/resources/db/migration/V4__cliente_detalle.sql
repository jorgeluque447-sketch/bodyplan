CREATE TABLE cliente_detalle (
  id_usuario BIGINT NOT NULL PRIMARY KEY,
  objetivo VARCHAR(60) NULL,
  id_coach BIGINT NULL,
  CONSTRAINT fk_cliente_usuario FOREIGN KEY (id_usuario)
    REFERENCES usuario(id_usuario) ON DELETE RESTRICT,
  CONSTRAINT fk_cliente_coach FOREIGN KEY (id_coach)
    REFERENCES usuario(id_usuario) ON DELETE RESTRICT,
  INDEX ix_cliente_coach (id_coach)
) ENGINE=InnoDB;