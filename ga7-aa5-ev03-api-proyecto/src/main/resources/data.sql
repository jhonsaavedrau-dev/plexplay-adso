-- Datos de ejemplo (ficticios) para probar la API.
INSERT INTO grupo (nombre, idioma, nivel) VALUES
  ('Francés A1 - Grupo 1', 'fr', 'A1'),
  ('Francés B1 - Grupo 2', 'fr', 'B1'),
  ('Inglés A1 - Grupo 1', 'en', 'A1');

INSERT INTO estudiante (nombre_completo, correo, fecha_nacimiento, grupo_id) VALUES
  ('Laura Méndez Ruiz', 'laura.mendez@ejemplo.co', DATE '2004-03-12', 1),
  ('Andrés Pabón Gélvez', 'andres.pabon@ejemplo.co', DATE '2003-11-02', 1),
  ('Sofía Carvajal Duarte', 'sofia.carvajal@ejemplo.co', DATE '2002-07-25', 2),
  ('Kevin Rozo Parada', 'kevin.rozo@ejemplo.co', DATE '2005-01-30', 3);

INSERT INTO leccion (codigo, titulo, idioma, nivel, unidad, minutos_estimados, xp) VALUES
  ('a1-saluer', 'Saludar y presentarse', 'fr', 'A1', 1, 12, 20),
  ('a1-nombres', 'Los números del 0 al 20', 'fr', 'A1', 1, 10, 15),
  ('a1-famille', 'Presentar a la familia', 'fr', 'A1', 2, 15, 25),
  ('b1-subjonctif', 'El subjuntivo presente', 'fr', 'B1', 3, 25, 60),
  ('en-a1-hello', 'Greetings and introductions', 'en', 'A1', 1, 12, 20);

INSERT INTO intento (estudiante_id, leccion_id, fecha, puntaje, segundos) VALUES
  (1, 1, DATE '2026-11-18', 92, 640),
  (1, 2, DATE '2026-11-19', 64, 580),
  (1, 2, DATE '2026-11-20', 85, 510),
  (2, 1, DATE '2026-11-20', 55, 700),
  (3, 4, DATE '2026-11-21', 78, 1420),
  (4, 5, DATE '2026-11-22', 100, 600);
