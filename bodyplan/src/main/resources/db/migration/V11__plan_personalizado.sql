ALTER TABLE cliente_detalle ADD COLUMN horario_texto VARCHAR(500) NULL AFTER id_coach;
ALTER TABLE cliente_detalle ADD COLUMN nutricion_texto VARCHAR(500) NULL AFTER horario_texto;