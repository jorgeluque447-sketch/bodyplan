CREATE DATABASE  IF NOT EXISTS `bodyplan` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `bodyplan`;
-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: bodyplan
-- ------------------------------------------------------
-- Server version	9.7.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
SET @MYSQLDUMP_TEMP_LOG_BIN = @@SESSION.SQL_LOG_BIN;
SET @@SESSION.SQL_LOG_BIN= 0;

--
-- GTID state at the beginning of the backup 
--

SET @@GLOBAL.GTID_PURGED=/*!80000 '+'*/ '94634020-4e5f-11f1-9d04-cc28aa0e564e:1-475';

--
-- Table structure for table `acceso`
--

DROP TABLE IF EXISTS `acceso`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `acceso` (
  `id_acceso` bigint NOT NULL AUTO_INCREMENT,
  `id_perfil` bigint NOT NULL,
  `id_modulo` bigint NOT NULL,
  `puede_consultar` tinyint(1) NOT NULL DEFAULT '0',
  `puede_crear` tinyint(1) NOT NULL DEFAULT '0',
  `puede_actualizar` tinyint(1) NOT NULL DEFAULT '0',
  `puede_desactivar` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id_acceso`),
  UNIQUE KEY `uk_acceso_perfil_modulo` (`id_perfil`,`id_modulo`),
  KEY `fk_acceso_modulo` (`id_modulo`),
  CONSTRAINT `fk_acceso_modulo` FOREIGN KEY (`id_modulo`) REFERENCES `modulo` (`id_modulo`) ON DELETE RESTRICT,
  CONSTRAINT `fk_acceso_perfil` FOREIGN KEY (`id_perfil`) REFERENCES `perfil` (`id_perfil`) ON DELETE RESTRICT,
  CONSTRAINT `ck_acceso_booleanos` CHECK (((`puede_consultar` in (0,1)) and (`puede_crear` in (0,1)) and (`puede_actualizar` in (0,1)) and (`puede_desactivar` in (0,1))))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `acceso`
--

LOCK TABLES `acceso` WRITE;
/*!40000 ALTER TABLE `acceso` DISABLE KEYS */;
INSERT INTO `acceso` VALUES (1,1,1,1,1,1,1),(2,1,2,1,0,0,0),(3,3,2,1,0,0,0),(4,2,2,1,0,0,0);
/*!40000 ALTER TABLE `acceso` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `calificacion_coach`
--

DROP TABLE IF EXISTS `calificacion_coach`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `calificacion_coach` (
  `id_calificacion` bigint NOT NULL AUTO_INCREMENT,
  `id_cliente` bigint NOT NULL,
  `id_coach` bigint NOT NULL,
  `puntaje` int NOT NULL,
  `comentario` varchar(255) COLLATE utf8mb4_0900_as_cs DEFAULT NULL,
  `fecha` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_calificacion`),
  KEY `ix_calif_coach` (`id_coach`),
  KEY `ix_calif_cliente_fecha` (`id_cliente`,`fecha`),
  CONSTRAINT `fk_calif_cliente` FOREIGN KEY (`id_cliente`) REFERENCES `usuario` (`id_usuario`) ON DELETE RESTRICT,
  CONSTRAINT `fk_calif_coach` FOREIGN KEY (`id_coach`) REFERENCES `usuario` (`id_usuario`) ON DELETE RESTRICT,
  CONSTRAINT `ck_calif_puntaje` CHECK ((`puntaje` between 1 and 5))
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `calificacion_coach`
--

LOCK TABLES `calificacion_coach` WRITE;
/*!40000 ALTER TABLE `calificacion_coach` DISABLE KEYS */;
INSERT INTO `calificacion_coach` VALUES (1,2,3,5,'Muy buen trato y explica bien los ejercicios','2026-10-26 13:00:11');
/*!40000 ALTER TABLE `calificacion_coach` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cliente_detalle`
--

DROP TABLE IF EXISTS `cliente_detalle`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cliente_detalle` (
  `id_usuario` bigint NOT NULL,
  `objetivo` varchar(60) COLLATE utf8mb4_0900_as_cs DEFAULT NULL,
  `id_coach` bigint DEFAULT NULL,
  `horario_texto` varchar(500) COLLATE utf8mb4_0900_as_cs DEFAULT NULL,
  `nutricion_texto` varchar(500) COLLATE utf8mb4_0900_as_cs DEFAULT NULL,
  `meta_peso_kg` decimal(5,2) DEFAULT NULL,
  `meta_cintura_cm` decimal(5,2) DEFAULT NULL,
  PRIMARY KEY (`id_usuario`),
  KEY `ix_cliente_coach` (`id_coach`),
  CONSTRAINT `fk_cliente_coach` FOREIGN KEY (`id_coach`) REFERENCES `usuario` (`id_usuario`) ON DELETE RESTRICT,
  CONSTRAINT `fk_cliente_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cliente_detalle`
--

LOCK TABLES `cliente_detalle` WRITE;
/*!40000 ALTER TABLE `cliente_detalle` DISABLE KEYS */;
INSERT INTO `cliente_detalle` VALUES (2,'Pérdida de grasa',3,'Martes-Jueves 14:00 a 15:30 pm','Series de 6 x 15',65.00,60.00),(4,'Fuerza',5,NULL,NULL,NULL,NULL),(6,'Hipertrofia',3,NULL,NULL,NULL,NULL);
/*!40000 ALTER TABLE `cliente_detalle` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cliente_rutina`
--

DROP TABLE IF EXISTS `cliente_rutina`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cliente_rutina` (
  `id_cliente_rutina` bigint NOT NULL AUTO_INCREMENT,
  `id_usuario` bigint NOT NULL,
  `id_rutina` bigint NOT NULL,
  `fecha_asignacion` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `activa` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_cliente_rutina`),
  KEY `fk_cr_rutina` (`id_rutina`),
  KEY `ix_cr_usuario_activa` (`id_usuario`,`activa`),
  CONSTRAINT `fk_cr_rutina` FOREIGN KEY (`id_rutina`) REFERENCES `rutina` (`id_rutina`) ON DELETE RESTRICT,
  CONSTRAINT `fk_cr_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`) ON DELETE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cliente_rutina`
--

LOCK TABLES `cliente_rutina` WRITE;
/*!40000 ALTER TABLE `cliente_rutina` DISABLE KEYS */;
INSERT INTO `cliente_rutina` VALUES (1,2,1,'2026-10-24 05:07:59',0),(2,2,1,'2026-10-27 06:42:45',0),(3,2,1,'2026-10-27 06:43:58',0),(4,6,2,'2026-10-27 22:06:27',1),(5,2,2,'2026-10-29 11:14:48',1);
/*!40000 ALTER TABLE `cliente_rutina` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `coach_detalle`
--

DROP TABLE IF EXISTS `coach_detalle`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `coach_detalle` (
  `id_usuario` bigint NOT NULL,
  `sueldo` decimal(10,2) NOT NULL,
  `especialidad` varchar(120) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `horario` varchar(120) COLLATE utf8mb4_0900_as_cs NOT NULL,
  PRIMARY KEY (`id_usuario`),
  CONSTRAINT `fk_coach_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`) ON DELETE RESTRICT,
  CONSTRAINT `ck_coach_sueldo` CHECK ((`sueldo` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `coach_detalle`
--

LOCK TABLES `coach_detalle` WRITE;
/*!40000 ALTER TABLE `coach_detalle` DISABLE KEYS */;
INSERT INTO `coach_detalle` VALUES (3,2500.00,'Fuerza e hipertrofia','Lun-Vie 10:00 a 13:00'),(5,1500.00,'nutricionista','martes a sabado . lun 10:00am a 16:00pm'),(7,1200.00,'CrossFit','Lun - miercoles . 09:30 a 17:00');
/*!40000 ALTER TABLE `coach_detalle` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ejercicio`
--

DROP TABLE IF EXISTS `ejercicio`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ejercicio` (
  `id_ejercicio` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `grupo_muscular` varchar(40) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `descripcion` varchar(255) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `como_hacerlo` varchar(500) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `foto_url` varchar(255) COLLATE utf8mb4_0900_as_cs DEFAULT NULL,
  `estado` tinyint(1) NOT NULL DEFAULT '1',
  `fecha_creacion` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_ejercicio`),
  CONSTRAINT `ck_ejercicio_estado` CHECK ((`estado` in (0,1)))
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ejercicio`
--

LOCK TABLES `ejercicio` WRITE;
/*!40000 ALTER TABLE `ejercicio` DISABLE KEYS */;
INSERT INTO `ejercicio` VALUES (1,'Press de banca','Pecho','Empuje horizontal con barra para pecho, hombros y tríceps.','Acuéstate, baja la barra al pecho con control y empuja sin despegar la espalda del banco.','/uploads/ejercicios/b0dcd5d7-3090-45e7-a146-a65cddd502f8.jpg',1,'2026-10-23 20:11:46'),(2,'Rutina pierna','Piernas','serires de 4 x 10','sentadillla arriba a bajo por 3 segundo lento en subir','/uploads/ejercicios/1e436150-a692-4707-8034-ee103c38e639.jpg',1,'2026-10-27 00:45:56');
/*!40000 ALTER TABLE `ejercicio` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `flyway_schema_history`
--

DROP TABLE IF EXISTS `flyway_schema_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `flyway_schema_history` (
  `installed_rank` int NOT NULL,
  `version` varchar(50) COLLATE utf8mb4_0900_as_cs DEFAULT NULL,
  `description` varchar(200) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `type` varchar(20) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `script` varchar(1000) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `checksum` int DEFAULT NULL,
  `installed_by` varchar(100) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `installed_on` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `execution_time` int NOT NULL,
  `success` tinyint(1) NOT NULL,
  PRIMARY KEY (`installed_rank`),
  KEY `flyway_schema_history_s_idx` (`success`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `flyway_schema_history`
--

LOCK TABLES `flyway_schema_history` WRITE;
/*!40000 ALTER TABLE `flyway_schema_history` DISABLE KEYS */;
INSERT INTO `flyway_schema_history` VALUES (1,'1','esquema sprint1','SQL','V1__esquema_sprint1.sql',-2089117021,'root','2026-10-22 00:05:28',106,1),(2,'2','persona telefono','SQL','V2__persona_telefono.sql',-1084798518,'root','2026-10-22 03:38:47',28,1),(3,'3','coach detalle','SQL','V3__coach_detalle.sql',-1886102093,'root','2026-10-23 18:01:35',28,1),(4,'4','cliente detalle','SQL','V4__cliente_detalle.sql',287803970,'root','2026-10-23 23:25:49',28,1),(5,'5','ejercicio','SQL','V5__ejercicio.sql',2074154396,'root','2026-10-24 01:09:59',21,1),(6,'6','membresia','SQL','V6__membresia.sql',-300040399,'root','2026-10-24 04:32:23',48,1),(7,'7','rutina','SQL','V7__rutina.sql',-257217963,'root','2026-10-24 05:03:16',58,1),(8,'8','progreso','SQL','V8__progreso.sql',2107394059,'root','2026-10-24 05:20:16',51,1),(9,'9','calificacion','SQL','V9__calificacion.sql',-1018947386,'root','2026-10-24 05:42:33',29,1),(10,'10','fix calificacion puntaje','SQL','V10__fix_calificacion_puntaje.sql',-1096172649,'root','2026-10-26 12:56:52',58,1),(11,'11','plan personalizado','SQL','V11__plan_personalizado.sql',-1177352547,'root','2026-10-29 00:22:18',34,1),(12,'12','metas cliente','SQL','V12__metas_cliente.sql',411776072,'root','2026-10-29 06:22:46',40,1);
/*!40000 ALTER TABLE `flyway_schema_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `gimnasio`
--

DROP TABLE IF EXISTS `gimnasio`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gimnasio` (
  `id_gimnasio` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(120) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `estado` tinyint(1) NOT NULL DEFAULT '1',
  `fecha_creacion` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_gimnasio`),
  CONSTRAINT `ck_gimnasio_estado` CHECK ((`estado` in (0,1)))
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `gimnasio`
--

LOCK TABLES `gimnasio` WRITE;
/*!40000 ALTER TABLE `gimnasio` DISABLE KEYS */;
INSERT INTO `gimnasio` VALUES (1,'Gimnasio Central',1,'2026-10-21 19:05:28');
/*!40000 ALTER TABLE `gimnasio` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `medicion`
--

DROP TABLE IF EXISTS `medicion`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `medicion` (
  `id_medicion` bigint NOT NULL AUTO_INCREMENT,
  `id_usuario` bigint NOT NULL,
  `id_registrado_por` bigint NOT NULL,
  `fecha` date NOT NULL,
  `peso` decimal(5,2) NOT NULL,
  `cintura` decimal(5,2) DEFAULT NULL,
  `pecho` decimal(5,2) DEFAULT NULL,
  `brazo` decimal(5,2) DEFAULT NULL,
  `observaciones` varchar(255) COLLATE utf8mb4_0900_as_cs DEFAULT NULL,
  `foto_url` varchar(255) COLLATE utf8mb4_0900_as_cs DEFAULT NULL,
  PRIMARY KEY (`id_medicion`),
  KEY `fk_medicion_registrador` (`id_registrado_por`),
  KEY `ix_medicion_usuario_fecha` (`id_usuario`,`fecha`),
  CONSTRAINT `fk_medicion_registrador` FOREIGN KEY (`id_registrado_por`) REFERENCES `usuario` (`id_usuario`) ON DELETE RESTRICT,
  CONSTRAINT `fk_medicion_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`) ON DELETE RESTRICT,
  CONSTRAINT `ck_medicion_peso` CHECK ((`peso` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `medicion`
--

LOCK TABLES `medicion` WRITE;
/*!40000 ALTER TABLE `medicion` DISABLE KEYS */;
INSERT INTO `medicion` VALUES (1,2,3,'2026-10-24',78.00,86.00,98.00,33.00,'Buen avance esta semana',NULL),(2,6,3,'2026-10-27',80.00,90.00,45.00,31.00,NULL,NULL);
/*!40000 ALTER TABLE `medicion` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `membresia`
--

DROP TABLE IF EXISTS `membresia`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `membresia` (
  `id_membresia` bigint NOT NULL AUTO_INCREMENT,
  `id_usuario` bigint NOT NULL,
  `id_plan` bigint NOT NULL,
  `fecha_inicio` date NOT NULL,
  `fecha_fin` date NOT NULL,
  `precio_pagado` decimal(10,2) NOT NULL,
  `medio_pago` varchar(20) COLLATE utf8mb4_0900_as_cs NOT NULL DEFAULT 'EFECTIVO',
  `fecha_registro` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_membresia`),
  KEY `fk_membresia_plan` (`id_plan`),
  KEY `ix_membresia_usuario_fin` (`id_usuario`,`fecha_fin`),
  CONSTRAINT `fk_membresia_plan` FOREIGN KEY (`id_plan`) REFERENCES `plan_membresia` (`id_plan`) ON DELETE RESTRICT,
  CONSTRAINT `fk_membresia_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`) ON DELETE RESTRICT,
  CONSTRAINT `ck_membresia_fechas` CHECK ((`fecha_fin` >= `fecha_inicio`)),
  CONSTRAINT `ck_membresia_medio` CHECK ((`medio_pago` in (_utf8mb4'EFECTIVO',_utf8mb4'TARJETA',_utf8mb4'TRANSFERENCIA',_utf8mb4'MERCADO_PAGO'))),
  CONSTRAINT `ck_membresia_precio` CHECK ((`precio_pagado` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `membresia`
--

LOCK TABLES `membresia` WRITE;
/*!40000 ALTER TABLE `membresia` DISABLE KEYS */;
INSERT INTO `membresia` VALUES (1,2,3,'2026-10-23','2027-10-23',880.00,'EFECTIVO','2026-10-23 23:34:55'),(2,4,2,'2026-10-27','2027-01-25',288.00,'TRANSFERENCIA','2026-10-27 00:54:35'),(3,6,1,'2026-10-27','2026-11-26',120.00,'EFECTIVO','2026-10-27 00:54:47');
/*!40000 ALTER TABLE `membresia` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `modulo`
--

DROP TABLE IF EXISTS `modulo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `modulo` (
  `id_modulo` bigint NOT NULL AUTO_INCREMENT,
  `codigo` varchar(40) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `nombre` varchar(80) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `estado` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_modulo`),
  UNIQUE KEY `uk_modulo_codigo` (`codigo`),
  CONSTRAINT `ck_modulo_estado` CHECK ((`estado` in (0,1)))
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `modulo`
--

LOCK TABLES `modulo` WRITE;
/*!40000 ALTER TABLE `modulo` DISABLE KEYS */;
INSERT INTO `modulo` VALUES (1,'GESTION_USUARIOS','Gestion de usuarios',1),(2,'MI_CUENTA','Mi cuenta',1);
/*!40000 ALTER TABLE `modulo` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `perfil`
--

DROP TABLE IF EXISTS `perfil`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `perfil` (
  `id_perfil` bigint NOT NULL AUTO_INCREMENT,
  `codigo` varchar(30) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `nombre` varchar(60) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `estado` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_perfil`),
  UNIQUE KEY `uk_perfil_codigo` (`codigo`),
  CONSTRAINT `ck_perfil_estado` CHECK ((`estado` in (0,1))),
  CONSTRAINT `ck_perfil_maestro` CHECK (((`codigo` <> _utf8mb4'ADMINISTRADOR') or (`estado` = true)))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `perfil`
--

LOCK TABLES `perfil` WRITE;
/*!40000 ALTER TABLE `perfil` DISABLE KEYS */;
INSERT INTO `perfil` VALUES (1,'ADMINISTRADOR','Administrador del gimnasio',1),(2,'ENTRENADOR','Entrenador',1),(3,'CLIENTE','Cliente',1);
/*!40000 ALTER TABLE `perfil` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `persona`
--

DROP TABLE IF EXISTS `persona`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `persona` (
  `id_persona` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `ape_paterno` varchar(100) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `ape_materno` varchar(100) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `dni` char(8) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `telefono` varchar(15) COLLATE utf8mb4_0900_as_cs DEFAULT NULL,
  `fecha_creacion` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `fecha_modificacion` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_persona`),
  UNIQUE KEY `uk_persona_dni` (`dni`),
  CONSTRAINT `ck_persona_dni` CHECK (regexp_like(`dni`,_utf8mb4'^[0-9]{8}$'))
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `persona`
--

LOCK TABLES `persona` WRITE;
/*!40000 ALTER TABLE `persona` DISABLE KEYS */;
INSERT INTO `persona` VALUES (1,'Administrador','Del','Sistema','00000001',NULL,'2026-10-21 19:27:32','2026-10-21 19:27:32'),(2,'Ana','Torres','Rojas','74839200','987654321','2026-10-23 12:46:38','2026-10-23 12:46:38'),(3,'Jorge','Luque','Vega','70112233','987111222','2026-10-23 13:12:37','2026-10-23 13:12:37'),(4,'Pedro','Cruz','León','70998877','987222333','2026-10-23 18:30:12','2026-10-23 18:30:12'),(5,'Leandro','Paredes','Mulan','45678912','987456123','2026-10-26 20:39:14','2026-10-26 20:39:14'),(6,'Vanessa','Martinez','Lopez','74859612','984561273','2026-10-26 20:54:45','2026-10-26 20:54:45'),(7,'fabian','torres','yamal','14526378','968571243','2026-10-27 17:09:54','2026-10-27 17:09:54');
/*!40000 ALTER TABLE `persona` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `plan_membresia`
--

DROP TABLE IF EXISTS `plan_membresia`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `plan_membresia` (
  `id_plan` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(40) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `precio` decimal(10,2) NOT NULL,
  `dias_duracion` int NOT NULL,
  `descuento_porcentaje` decimal(5,2) NOT NULL DEFAULT '0.00',
  `beneficio` varchar(150) COLLATE utf8mb4_0900_as_cs DEFAULT NULL,
  `estado` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_plan`),
  UNIQUE KEY `uk_plan_nombre` (`nombre`),
  CONSTRAINT `ck_plan_descuento` CHECK ((`descuento_porcentaje` between 0 and 100)),
  CONSTRAINT `ck_plan_dias` CHECK ((`dias_duracion` > 0)),
  CONSTRAINT `ck_plan_precio` CHECK ((`precio` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `plan_membresia`
--

LOCK TABLES `plan_membresia` WRITE;
/*!40000 ALTER TABLE `plan_membresia` DISABLE KEYS */;
INSERT INTO `plan_membresia` VALUES (1,'Mensual',120.00,30,0.00,NULL,1),(2,'Trimestral',320.00,90,10.00,'1 evaluación física gratis',1),(3,'Anual',1100.00,365,20.00,'Evaluación nutricional y polo de regalo',1);
/*!40000 ALTER TABLE `plan_membresia` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `rutina`
--

DROP TABLE IF EXISTS `rutina`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `rutina` (
  `id_rutina` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(80) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `id_coach` bigint NOT NULL,
  `estado` tinyint(1) NOT NULL DEFAULT '1',
  `fecha_creacion` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_rutina`),
  KEY `fk_rutina_coach` (`id_coach`),
  CONSTRAINT `fk_rutina_coach` FOREIGN KEY (`id_coach`) REFERENCES `usuario` (`id_usuario`) ON DELETE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `rutina`
--

LOCK TABLES `rutina` WRITE;
/*!40000 ALTER TABLE `rutina` DISABLE KEYS */;
INSERT INTO `rutina` VALUES (1,'Fuerza A',3,1,'2026-10-24 00:05:21'),(2,'black total',3,1,'2026-10-27 17:06:16');
/*!40000 ALTER TABLE `rutina` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `rutina_ejercicio`
--

DROP TABLE IF EXISTS `rutina_ejercicio`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `rutina_ejercicio` (
  `id_rutina_ejercicio` bigint NOT NULL AUTO_INCREMENT,
  `id_rutina` bigint NOT NULL,
  `id_ejercicio` bigint NOT NULL,
  `orden` int NOT NULL,
  `series` int NOT NULL,
  `repeticiones` varchar(20) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `descanso_segundos` int NOT NULL DEFAULT '60',
  PRIMARY KEY (`id_rutina_ejercicio`),
  UNIQUE KEY `uk_re_orden` (`id_rutina`,`orden`),
  KEY `fk_re_ejercicio` (`id_ejercicio`),
  CONSTRAINT `fk_re_ejercicio` FOREIGN KEY (`id_ejercicio`) REFERENCES `ejercicio` (`id_ejercicio`) ON DELETE RESTRICT,
  CONSTRAINT `fk_re_rutina` FOREIGN KEY (`id_rutina`) REFERENCES `rutina` (`id_rutina`) ON DELETE CASCADE,
  CONSTRAINT `ck_re_series` CHECK ((`series` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `rutina_ejercicio`
--

LOCK TABLES `rutina_ejercicio` WRITE;
/*!40000 ALTER TABLE `rutina_ejercicio` DISABLE KEYS */;
INSERT INTO `rutina_ejercicio` VALUES (1,1,1,1,4,'10',90),(2,2,1,1,10,'10',60),(3,2,2,2,4,'10',60);
/*!40000 ALTER TABLE `rutina_ejercicio` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sesion_entrenamiento`
--

DROP TABLE IF EXISTS `sesion_entrenamiento`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sesion_entrenamiento` (
  `id_sesion` bigint NOT NULL AUTO_INCREMENT,
  `id_usuario` bigint NOT NULL,
  `id_rutina` bigint NOT NULL,
  `fecha` date NOT NULL,
  `completada` tinyint(1) NOT NULL DEFAULT '1',
  `fecha_registro` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_sesion`),
  KEY `fk_sesion_rutina` (`id_rutina`),
  KEY `ix_sesion_usuario_fecha` (`id_usuario`,`fecha`),
  CONSTRAINT `fk_sesion_rutina` FOREIGN KEY (`id_rutina`) REFERENCES `rutina` (`id_rutina`) ON DELETE RESTRICT,
  CONSTRAINT `fk_sesion_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`) ON DELETE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sesion_entrenamiento`
--

LOCK TABLES `sesion_entrenamiento` WRITE;
/*!40000 ALTER TABLE `sesion_entrenamiento` DISABLE KEYS */;
INSERT INTO `sesion_entrenamiento` VALUES (1,2,1,'2026-10-24',1,'2026-10-24 00:22:33'),(2,2,1,'2026-10-27',1,'2026-10-27 18:03:05'),(3,2,1,'2026-10-27',1,'2026-10-27 18:10:24'),(4,2,1,'2026-10-29',0,'2026-10-29 06:11:53'),(5,2,2,'2026-10-29',1,'2026-10-29 07:18:09');
/*!40000 ALTER TABLE `sesion_entrenamiento` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario`
--

DROP TABLE IF EXISTS `usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario` (
  `id_usuario` bigint NOT NULL AUTO_INCREMENT,
  `id_persona` bigint NOT NULL,
  `id_gimnasio` bigint NOT NULL,
  `id_perfil` bigint NOT NULL,
  `correo` varchar(254) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `password_hash` varchar(255) COLLATE utf8mb4_0900_as_cs NOT NULL,
  `estado` tinyint(1) NOT NULL DEFAULT '1',
  `fecha_creacion` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_usuario`),
  UNIQUE KEY `uk_usuario_persona` (`id_persona`),
  UNIQUE KEY `uk_usuario_correo` (`correo`),
  KEY `fk_usuario_perfil` (`id_perfil`),
  KEY `ix_usuario_gym_estado_id` (`id_gimnasio`,`estado`,`id_usuario`),
  CONSTRAINT `fk_usuario_gimnasio` FOREIGN KEY (`id_gimnasio`) REFERENCES `gimnasio` (`id_gimnasio`) ON DELETE RESTRICT,
  CONSTRAINT `fk_usuario_perfil` FOREIGN KEY (`id_perfil`) REFERENCES `perfil` (`id_perfil`) ON DELETE RESTRICT,
  CONSTRAINT `fk_usuario_persona` FOREIGN KEY (`id_persona`) REFERENCES `persona` (`id_persona`) ON DELETE RESTRICT,
  CONSTRAINT `ck_usuario_estado` CHECK ((`estado` in (0,1)))
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_cs;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario`
--

LOCK TABLES `usuario` WRITE;
/*!40000 ALTER TABLE `usuario` DISABLE KEYS */;
INSERT INTO `usuario` VALUES (1,1,1,1,'admin@bodyplan.test','$argon2id$v=19$m=16384,t=2,p=1$w5yVNzHOuwlMmJiK7pY2sw$D2197nSbuvBV+vzSEt5kga/HD2mEorYw5HiZzIrn55Q',1,'2026-10-21 19:27:32'),(2,2,1,3,'anatorres@gmail.com','$argon2id$v=19$m=16384,t=2,p=1$cV86X89DI+Jk6yMEI5pGBQ$mFq6NBL8Tvhi9MGK/xVPSP0SKqsziPHTFLlwMp7+Rwg',1,'2026-10-23 12:46:38'),(3,3,1,2,'jorgecoach01@gmail.com','$argon2id$v=19$m=16384,t=2,p=1$Q2+2QrZUMwdtbYHGKukp8w$QyEDyiGb4bUyatCqdiHo3BLzP/yr+Cc9uEOS9ysLmPg',1,'2026-10-23 13:12:37'),(4,4,1,3,'pedro.cruz@gmail.com','$argon2id$v=19$m=16384,t=2,p=1$jBeD2jWZrK04J3R1hWa+dQ$n1AkhvWoiEsG0g1Y49B1edGNfZ154CVHyH3GSuhFBWI',1,'2026-10-23 18:30:12'),(5,5,1,2,'leandro@gmail.com','$argon2id$v=19$m=16384,t=2,p=1$BRFYF/Wcc7DsLV0seLsSIg$czNoydy+5Zs2SVApmDNcnlpKI6Yn0sqQr0d4so7QzFw',1,'2026-10-26 20:39:15'),(6,6,1,3,'vanessa@gmail.com','$argon2id$v=19$m=16384,t=2,p=1$siAxssyIdbI2fKNcBOu16g$Gt2Zx3kJgs9G8B/rURHotbN+YUounH6LCSaBKE+YKe8',1,'2026-10-26 20:54:45'),(7,7,1,2,'fabiancoach@gmail.com','$argon2id$v=19$m=16384,t=2,p=1$vAkp44r8WwPvIs0iDE8baA$QnvY+Ww8Dh9KB/GFT7eWffRSJXbX0Ihyye2wtXJkdOE',1,'2026-10-27 17:09:54');
/*!40000 ALTER TABLE `usuario` ENABLE KEYS */;
UNLOCK TABLES;
SET @@SESSION.SQL_LOG_BIN = @MYSQLDUMP_TEMP_LOG_BIN;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-10-29  7:48:50
