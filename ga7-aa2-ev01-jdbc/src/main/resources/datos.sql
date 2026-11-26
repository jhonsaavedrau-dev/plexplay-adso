-- Datos de ejemplo. Los nombres y correos son ficticios.
INSERT INTO grupo (nombre, idioma, nivel) VALUES
  ('Francés A1 - Grupo 1', 'fr', 'A1'),
  ('Francés B1 - Grupo 2', 'fr', 'B1'),
  ('Inglés A1 - Grupo 1',  'en', 'A1');

INSERT INTO estudiante (id_grupo, nombre_completo, correo, fecha_nacimiento, xp_total, racha_dias) VALUES
  (1, 'Laura Méndez Ruiz',     'laura.mendez@ejemplo.co',   DATE '2004-03-12', 1250, 6),
  (1, 'Andrés Pabón Gélvez',   'andres.pabon@ejemplo.co',   DATE '2003-11-02',  840, 2),
  (2, 'Sofía Carvajal Duarte', 'sofia.carvajal@ejemplo.co', DATE '2002-07-25', 3920, 15),
  (3, 'Kevin Rozo Parada',     'kevin.rozo@ejemplo.co',     DATE '2005-01-30',  310, 1);
