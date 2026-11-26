-- Esquema del módulo «Panel docente» de PLEX PLAY.
-- Se escribe en SQL compatible con PostgreSQL (motor de Supabase);
-- localmente lo ejecuta H2 en modo PostgreSQL.

CREATE TABLE IF NOT EXISTS grupo (
  id_grupo     SERIAL PRIMARY KEY,
  nombre       VARCHAR(60)  NOT NULL UNIQUE,
  idioma       VARCHAR(2)   NOT NULL CHECK (idioma IN ('fr', 'en')),
  nivel        VARCHAR(4)   NOT NULL CHECK (nivel IN ('A1', 'A2', 'B1', 'B2', 'C1')),
  creado_en    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS estudiante (
  id_estudiante     SERIAL PRIMARY KEY,
  id_grupo          INTEGER      NOT NULL REFERENCES grupo (id_grupo),
  nombre_completo   VARCHAR(80)  NOT NULL,
  correo            VARCHAR(100) NOT NULL UNIQUE,
  fecha_nacimiento  DATE         NOT NULL,
  xp_total          INTEGER      NOT NULL DEFAULT 0 CHECK (xp_total >= 0),
  racha_dias        INTEGER      NOT NULL DEFAULT 0 CHECK (racha_dias >= 0),
  activo            BOOLEAN      NOT NULL DEFAULT TRUE,
  creado_en         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_estudiante_grupo ON estudiante (id_grupo);
