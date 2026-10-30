CREATE TABLE rutina (
  id_rutina BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(80) NOT NULL,
  id_coach BIGINT NOT NULL,
  estado BOOLEAN NOT NULL DEFAULT TRUE,
  fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_rutina_coach FOREIGN KEY (id_coach)
    REFERENCES usuario(id_usuario) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE rutina_ejercicio (
  id_rutina_ejercicio BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  id_rutina BIGINT NOT NULL,
  id_ejercicio BIGINT NOT NULL,
  orden INT NOT NULL,
  series INT NOT NULL,
  repeticiones VARCHAR(20) NOT NULL,
  descanso_segundos INT NOT NULL DEFAULT 60,
  CONSTRAINT fk_re_rutina FOREIGN KEY (id_rutina)
    REFERENCES rutina(id_rutina) ON DELETE CASCADE,
  CONSTRAINT fk_re_ejercicio FOREIGN KEY (id_ejercicio)
    REFERENCES ejercicio(id_ejercicio) ON DELETE RESTRICT,
  CONSTRAINT uk_re_orden UNIQUE (id_rutina, orden),
  CONSTRAINT ck_re_series CHECK (series > 0)
) ENGINE=InnoDB;

CREATE TABLE cliente_rutina (
  id_cliente_rutina BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  id_usuario BIGINT NOT NULL,
  id_rutina BIGINT NOT NULL,
  fecha_asignacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  activa BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT fk_cr_usuario FOREIGN KEY (id_usuario)
    REFERENCES usuario(id_usuario) ON DELETE RESTRICT,
  CONSTRAINT fk_cr_rutina FOREIGN KEY (id_rutina)
    REFERENCES rutina(id_rutina) ON DELETE RESTRICT,
  INDEX ix_cr_usuario_activa (id_usuario, activa)
) ENGINE=InnoDB;