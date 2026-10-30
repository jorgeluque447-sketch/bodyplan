CREATE TABLE coach_detalle (
  id_usuario BIGINT NOT NULL PRIMARY KEY,
  sueldo DECIMAL(10,2) NOT NULL,
  especialidad VARCHAR(120) NOT NULL,
  horario VARCHAR(120) NOT NULL,
  CONSTRAINT fk_coach_usuario FOREIGN KEY (id_usuario)
    REFERENCES usuario(id_usuario) ON DELETE RESTRICT,
  CONSTRAINT ck_coach_sueldo CHECK (sueldo >= 0)
) ENGINE=InnoDB;