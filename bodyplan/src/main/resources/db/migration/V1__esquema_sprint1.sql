-- BodyPlan · Migración V1 · Sprint 1 (autenticación y gestión de usuarios)
-- Basada en el Apéndice A del documento BodyPlan Hito 2.
-- Ubicación en el proyecto: src/main/resources/db/migration/V1__esquema_sprint1.sql
-- La base "bodyplan" ya debe existir (utf8mb4). Flyway crea las tablas.

CREATE TABLE gimnasio (
  id_gimnasio BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(120) NOT NULL,
  estado BOOLEAN NOT NULL DEFAULT TRUE,
  fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT ck_gimnasio_estado CHECK (estado IN (0,1))
) ENGINE=InnoDB;

CREATE TABLE persona (
  id_persona BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  ape_paterno VARCHAR(100) NOT NULL,
  ape_materno VARCHAR(100) NOT NULL,
  dni CHAR(8) NOT NULL,
  fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
    ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uk_persona_dni UNIQUE (dni),
  CONSTRAINT ck_persona_dni CHECK (dni REGEXP '^[0-9]{8}$')
) ENGINE=InnoDB;

CREATE TABLE perfil (
  id_perfil BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  codigo VARCHAR(30) NOT NULL,
  nombre VARCHAR(60) NOT NULL,
  estado BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT uk_perfil_codigo UNIQUE (codigo),
  CONSTRAINT ck_perfil_estado CHECK (estado IN (0,1)),
  CONSTRAINT ck_perfil_maestro CHECK (codigo <> 'ADMINISTRADOR' OR estado = TRUE)
) ENGINE=InnoDB;

CREATE TABLE modulo (
  id_modulo BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  codigo VARCHAR(40) NOT NULL,
  nombre VARCHAR(80) NOT NULL,
  estado BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT uk_modulo_codigo UNIQUE (codigo),
  CONSTRAINT ck_modulo_estado CHECK (estado IN (0,1))
) ENGINE=InnoDB;

CREATE TABLE usuario (
  id_usuario BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  id_persona BIGINT NOT NULL,
  id_gimnasio BIGINT NOT NULL,
  id_perfil BIGINT NOT NULL,
  correo VARCHAR(254) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  estado BOOLEAN NOT NULL DEFAULT TRUE,
  fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_usuario_persona UNIQUE (id_persona),
  CONSTRAINT uk_usuario_correo UNIQUE (correo),
  CONSTRAINT ck_usuario_estado CHECK (estado IN (0,1)),
  CONSTRAINT fk_usuario_persona FOREIGN KEY (id_persona)
    REFERENCES persona(id_persona) ON DELETE RESTRICT,
  CONSTRAINT fk_usuario_gimnasio FOREIGN KEY (id_gimnasio)
    REFERENCES gimnasio(id_gimnasio) ON DELETE RESTRICT,
  CONSTRAINT fk_usuario_perfil FOREIGN KEY (id_perfil)
    REFERENCES perfil(id_perfil) ON DELETE RESTRICT,
  INDEX ix_usuario_gym_estado_id (id_gimnasio, estado, id_usuario)
) ENGINE=InnoDB;

CREATE TABLE acceso (
  id_acceso BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  id_perfil BIGINT NOT NULL,
  id_modulo BIGINT NOT NULL,
  puede_consultar BOOLEAN NOT NULL DEFAULT FALSE,
  puede_crear BOOLEAN NOT NULL DEFAULT FALSE,
  puede_actualizar BOOLEAN NOT NULL DEFAULT FALSE,
  puede_desactivar BOOLEAN NOT NULL DEFAULT FALSE,
  CONSTRAINT uk_acceso_perfil_modulo UNIQUE (id_perfil, id_modulo),
  CONSTRAINT fk_acceso_perfil FOREIGN KEY (id_perfil)
    REFERENCES perfil(id_perfil) ON DELETE RESTRICT,
  CONSTRAINT fk_acceso_modulo FOREIGN KEY (id_modulo)
    REFERENCES modulo(id_modulo) ON DELETE RESTRICT,
  CONSTRAINT ck_acceso_booleanos CHECK (
    puede_consultar IN (0,1) AND puede_crear IN (0,1)
    AND puede_actualizar IN (0,1) AND puede_desactivar IN (0,1))
) ENGINE=InnoDB;

-- Datos iniciales: perfiles, módulos y permisos
INSERT INTO perfil (codigo, nombre) VALUES
  ('ADMINISTRADOR', 'Administrador del gimnasio'),
  ('ENTRENADOR', 'Entrenador'),
  ('CLIENTE', 'Cliente');

INSERT INTO modulo (codigo, nombre) VALUES
  ('GESTION_USUARIOS', 'Gestion de usuarios'),
  ('MI_CUENTA', 'Mi cuenta');

-- El administrador tiene las cuatro operaciones sobre la gestión de usuarios
INSERT INTO acceso (id_perfil, id_modulo, puede_consultar, puede_crear, puede_actualizar, puede_desactivar)
SELECT p.id_perfil, m.id_modulo, TRUE, TRUE, TRUE, TRUE
FROM perfil p CROSS JOIN modulo m
WHERE p.codigo = 'ADMINISTRADOR' AND m.codigo = 'GESTION_USUARIOS';

-- Los tres perfiles pueden consultar su propia cuenta
INSERT INTO acceso (id_perfil, id_modulo, puede_consultar)
SELECT p.id_perfil, m.id_modulo, TRUE
FROM perfil p CROSS JOIN modulo m
WHERE m.codigo = 'MI_CUENTA';

-- Gimnasio inicial. La cuenta del administrador maestro NO se crea aquí:
-- necesita un hash Argon2id, que genera la aplicación al arrancar.
INSERT INTO gimnasio (nombre) VALUES ('Gimnasio Central');
