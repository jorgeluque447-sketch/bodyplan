ALTER TABLE cliente_detalle ADD COLUMN meta_peso_kg DECIMAL(5,2) NULL AFTER nutricion_texto;
ALTER TABLE cliente_detalle ADD COLUMN meta_cintura_cm DECIMAL(5,2) NULL AFTER meta_peso_kg;