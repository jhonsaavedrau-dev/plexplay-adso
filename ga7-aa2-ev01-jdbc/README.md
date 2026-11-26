# GA7-220501096-AA2-EV01 · Codificación de módulos del software (JDBC)

Módulo **Panel docente** de PLEX PLAY: el docente gestiona a los estudiantes de sus grupos.
Es una aplicación Java de consola que se conecta a la base de datos por **JDBC** y tiene
las cuatro operaciones: **insertar, consultar, actualizar y eliminar**.

## Artefactos en los que se basa

| Artefacto | Cómo se refleja en el código |
|---|---|
| Diagrama de clases | `Estudiante` y `Grupo` (modelo), `EstudianteDao` (interfaz) y `EstudianteDaoJdbc` (implementación) |
| Historias de usuario | HU-01 registrar, HU-02 consultar y listar por grupo, HU-03 actualizar, HU-04 eliminar estudiante |
| Plan de trabajo (GA7-AA1-EV01) | Java 17, JDBC, H2 en modo PostgreSQL, Maven, Git y GitHub |
| Estándares (GA7-AA1-EV02) | paquetes en minúscula, clases en PascalCase, métodos y variables en camelCase, constantes en MAYÚSCULAS |

## Estructura

```
src/main/java/co/plexplay/docente/
├── app/AplicacionConsola.java     menú de consola (vista)
├── conexion/ConexionBD.java       conexión JDBC con DriverManager
├── modelo/Estudiante.java, Grupo.java
├── dao/EstudianteDao.java         operaciones CRUD (interfaz)
├── dao/EstudianteDaoJdbc.java     CRUD con PreparedStatement
├── dao/GrupoDaoJdbc.java
└── servicio/EstudianteServicio.java  reglas y validaciones
src/main/resources/schema.sql, datos.sql
src/test/java/.../EstudianteServicioTest.java  8 pruebas JUnit
```

## Cómo ejecutarlo

Requiere Java 17 o superior y Maven.

```
mvn test            # corre las 8 pruebas
mvn compile exec:java   # abre el menú
```

La base de datos se crea sola en `./datos/` con datos de ejemplo ficticios. Para usar
PostgreSQL se definen `PLX_DB_URL`, `PLX_DB_USUARIO` y `PLX_DB_CLAVE`; las credenciales
nunca se escriben en el código.

## Validaciones

- Nombre: solo letras, espacios, apóstrofos y guiones; de 3 a 80 caracteres; nombre y apellido.
- Correo: formato válido, máximo 100 caracteres y sin repetir.
- Fecha de nacimiento: formato AAAA-MM-DD, no futura, edad entre 14 y 100 años.
- XP entre 0 y 1.000.000; racha entre 0 y 3.650 días; el grupo debe existir.
- Todas las consultas usan `PreparedStatement`, así se evita la inyección SQL.

Jhon Alexander Saavedra Badillo · Ficha 3186664
