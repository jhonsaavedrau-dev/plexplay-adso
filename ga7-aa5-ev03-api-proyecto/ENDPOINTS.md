# Endpoints · API del panel docente de PLEX PLAY

- URL base local: `http://localhost:8084`
- Documentación interactiva (Swagger UI): `http://localhost:8084/swagger-ui.html`
- Especificación OpenAPI en JSON: `http://localhost:8084/v3/api-docs`
- Respuesta común: `{ "exito": true|false, "mensaje": "...", "datos": ... }`
- Todos los servicios, menos registro y login, exigen `Authorization: Bearer <token>`.

## 1. Autenticación

| Método | Endpoint | Descripción | Códigos |
|---|---|---|---|
| POST | `/api/auth/registro` | Registra un docente `{usuario, nombre, clave}` | 201, 400, 409 |
| POST | `/api/auth/login` | Inicia sesión `{usuario, clave}` y devuelve `datos.token` (dura 8 horas) | 200, 400, 401, 423 |
| GET | `/api/auth/yo` | Datos del docente dueño del token | 200, 401 |
| POST | `/api/auth/salir` | Cierra la sesión: el token deja de servir | 200, 401 |

## 2. Grupos

| Método | Endpoint | Descripción | Códigos |
|---|---|---|---|
| GET | `/api/grupos` | Lista los grupos | 200 |
| GET | `/api/grupos/{id}` | Consulta un grupo | 200, 404 |
| POST | `/api/grupos` | Crea `{nombre, idioma: fr|en, nivel: A1..C1}` | 201, 400, 409 |
| PUT | `/api/grupos/{id}` | Actualiza un grupo | 200, 400, 404, 409 |
| DELETE | `/api/grupos/{id}` | Elimina un grupo sin estudiantes | 200, 404, 409 |
| GET | `/api/grupos/{id}/progreso` | Progreso de todos los estudiantes del grupo | 200, 404 |

## 3. Estudiantes

| Método | Endpoint | Descripción | Códigos |
|---|---|---|---|
| GET | `/api/estudiantes?grupo={id}` | Lista estudiantes (filtro opcional por grupo) | 200 |
| GET | `/api/estudiantes/{id}` | Consulta un estudiante | 200, 404 |
| POST | `/api/estudiantes` | Registra `{nombreCompleto, correo, fechaNacimiento: AAAA-MM-DD, idGrupo}` | 201, 400, 404, 409 |
| PUT | `/api/estudiantes/{id}` | Actualiza un estudiante | 200, 400, 404, 409 |
| DELETE | `/api/estudiantes/{id}` | Elimina un estudiante sin intentos | 200, 404, 409 |
| GET | `/api/estudiantes/{id}/intentos` | Historial de intentos | 200, 404 |
| GET | `/api/estudiantes/{id}/progreso` | Intentos, lecciones aprobadas, XP ganado y promedio | 200, 404 |

## 4. Lecciones

| Método | Endpoint | Descripción | Códigos |
|---|---|---|---|
| GET | `/api/lecciones?idioma=fr&nivel=A1` | Lista lecciones (filtros opcionales, juntos) | 200 |
| GET | `/api/lecciones/{id}` | Consulta una lección | 200, 404 |
| POST | `/api/lecciones` | Crea `{codigo, titulo, idioma, nivel, unidad, minutosEstimados, xp}` | 201, 400, 409 |
| PUT | `/api/lecciones/{id}` | Actualiza una lección | 200, 400, 404, 409 |
| DELETE | `/api/lecciones/{id}` | Elimina una lección sin intentos | 200, 404, 409 |

## 5. Intentos

| Método | Endpoint | Descripción | Códigos |
|---|---|---|---|
| POST | `/api/intentos` | Registra `{idEstudiante, idLeccion, fecha, puntaje: 0..100, segundos: 30..7200}`. Se aprueba con 70 o más | 201, 400, 404 |

## Significado de los códigos

| Código | Cuándo |
|---|---|
| 200 / 201 | Operación correcta / recurso creado |
| 400 | Datos inválidos: el campo `datos` trae el error de cada campo |
| 401 | Falta el token, es falso, venció o se cerró la sesión; o login incorrecto |
| 404 | El recurso no existe |
| 409 | Conflicto: dato repetido o el recurso tiene dependencias |
| 423 | Cuenta bloqueada 5 minutos tras 5 intentos fallidos |
