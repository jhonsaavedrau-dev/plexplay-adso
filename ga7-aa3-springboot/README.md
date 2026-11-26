# GA7-220501096-AA3-EV01 y EV02 · Módulo con framework: Lecciones y progreso

Módulo del **panel docente de PLEX PLAY** construido con el framework **Spring Boot 3.5**
(Spring MVC, Thymeleaf, Spring Data JPA y Bean Validation). El docente gestiona las lecciones
de los cursos, registra los intentos de sus estudiantes y consulta su progreso.

## Historias de usuario

| HU | Como docente quiero… | Pantalla |
|---|---|---|
| HU-05 | registrar las lecciones de un curso con su código, nivel, duración y XP | `/lecciones/nueva` |
| HU-06 | editar y eliminar lecciones, sin perder el historial de los estudiantes | `/lecciones` |
| HU-07 | registrar el intento de un estudiante en una lección (fecha, puntaje, tiempo) | `/intentos/nuevo` |
| HU-08 | ver el progreso de cada estudiante: aprobadas, XP ganado y promedio | `/progreso` y `/progreso/{id}` |

## Capas

```
co.plexplay.lecciones
├── modelo/        Leccion, Intento, Estudiante (entidades JPA con validaciones)
├── repositorio/   interfaces Spring Data JPA (las consultas se generan por el nombre del método)
├── servicio/      LeccionServicio, ProgresoServicio (reglas del negocio)
└── controlador/   LeccionControlador, ProgresoControlador (Spring MVC + Thymeleaf)
```

## Validaciones

| Tipo | Regla |
|---|---|
| Textos | código y título obligatorios |
| Caracteres especiales | el código solo admite minúsculas, números y guiones; el título no admite `< > { } $` |
| Longitudes | código de 3 a 30 caracteres; título de 5 a 80 |
| Números | unidad 1 a 20, duración 3 a 90 min, XP 5 a 500, puntaje 0 a 100, tiempo 30 a 7200 s; texto en un campo numérico da error |
| Fechas | la fecha del intento no puede estar en el futuro |
| Negocio | código de lección único; no se elimina una lección con intentos; se aprueba con 70 o más |

## Cómo ejecutarlo

Requiere Java 17 o superior y Maven.

```
mvn test               # 6 pruebas con MockMvc (una o más por historia de usuario)
mvn spring-boot:run    # http://localhost:8082
```

Jhon Alexander Saavedra Badillo · Ficha 3186664
