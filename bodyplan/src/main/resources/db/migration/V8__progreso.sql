CREATE TABLE sesion_entrenamiento (
  id_sesion BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  id_usuario BIGINT NOT NULL,
  id_rutina BIGINT NOT NULL,
  fecha DATE NOT NULL,
  completada BOOLEAN NOT NULL DEFAULT TRUE,
  fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_sesion_usuario FOREIGN KEY (id_usuario)
    REFERENCES usuario(id_usuario) ON DELETE RESTRICT,
  CONSTRAINT fk_sesion_rutina FOREIGN KEY (id_rutina)
    REFERENCES rutina(id_rutina) ON DELETE RESTRICT,
  INDEX ix_sesion_usuario_fecha (id_usuario, fecha)
) ENGINE=InnoDB;

CREATE TABLE medicion (
  id_medicion BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  id_usuario BIGINT NOT NULL,
  id_registrado_por BIGINT NOT NULL,
  fecha DATE NOT NULL,
  peso DECIMAL(5,2) NOT NULL,
  cintura DECIMAL(5,2) NULL,
  pecho DECIMAL(5,2) NULL,
  brazo DECIMAL(5,2) NULL,
  observaciones VARCHAR(255) NULL,
  foto_url VARCHAR(255) NULL,
  CONSTRAINT fk_medicion_usuario FOREIGN KEY (id_usuario)
    REFERENCES usuario(id_usuario) ON DELETE RESTRICT,
  CONSTRAINT fk_medicion_registrador FOREIGN KEY (id_registrado_por)
    REFERENCES usuario(id_usuario) ON DELETE RESTRICT,
  CONSTRAINT ck_medicion_peso CHECK (peso > 0),
  INDEX ix_medicion_usuario_fecha (id_usuario, fecha)
) ENGINE=InnoDB;