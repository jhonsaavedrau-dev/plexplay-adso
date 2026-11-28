-- Base de datos de prueba de PLEX PLAY (GA10-AA5). Datos ficticios de ejemplo.
CREATE DATABASE IF NOT EXISTS plexplay CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE plexplay;
CREATE TABLE IF NOT EXISTS nivel (
  codigo CHAR(2) PRIMARY KEY,
  nombre VARCHAR(40) NOT NULL,
  lecciones INT NOT NULL
);
INSERT INTO nivel VALUES
 ('A1','Acceso',24),('A2','Plataforma',26),('B1','Umbral',30),('B2','Avanzado',32),('C1','Dominio operativo',28)
ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), lecciones = VALUES(lecciones);
CREATE USER IF NOT EXISTS 'plexplay'@'%' IDENTIFIED BY 'Plexplay2026';
GRANT SELECT ON plexplay.* TO 'plexplay'@'%';
FLUSH PRIVILEGES;
