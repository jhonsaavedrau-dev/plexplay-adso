# Endpoints · Servicio web de autenticación de PLEX PLAY

URL base local: `http://localhost:8083`
Todas las peticiones y respuestas usan JSON (`Content-Type: application/json`).

Formato de respuesta:

```json
{ "exito": true, "mensaje": "texto para mostrar", "datos": { } }
```

| Método | Endpoint | Cuerpo | Respuestas |
|---|---|---|---|
| GET | `/api/auth/estado` | — | 200 el servicio está en línea |
| POST | `/api/auth/registro` | `{ "usuario", "nombre", "clave" }` | 201 registrado · 400 datos inválidos · 409 usuario repetido |
| POST | `/api/auth/login` | `{ "usuario", "clave" }` | 200 autenticación satisfactoria · 401 error en la autenticación · 423 cuenta bloqueada · 400 datos inválidos |

## Reglas

- `usuario`: 4 a 30 caracteres; letras, números, punto o guion bajo. No distingue mayúsculas.
- `nombre`: 3 a 80 caracteres.
- `clave`: 8 a 72 caracteres, con al menos una letra y un número. Se guarda con BCrypt.
- Tras 5 intentos fallidos seguidos, la cuenta se bloquea 5 minutos (423 Locked).
- El mensaje de error del login es el mismo si el usuario no existe o si la clave está mal.

## Ejemplos

```
POST /api/auth/registro
{ "usuario": "profe.laura", "nombre": "Laura Gómez", "clave": "Frances2026" }

201 Created
{ "exito": true, "mensaje": "Registro exitoso. Ya puedes iniciar sesión.",
  "datos": { "id": 1, "usuario": "profe.laura", "nombre": "Laura Gómez" } }
```

```
POST /api/auth/login
{ "usuario": "profe.laura", "clave": "Frances2026" }

200 OK
{ "exito": true, "mensaje": "Autenticación satisfactoria. Bienvenido(a), Laura Gómez.",
  "datos": { "usuario": "profe.laura" } }
```

```
POST /api/auth/login
{ "usuario": "profe.laura", "clave": "otraClave1" }

401 Unauthorized
{ "exito": false, "mensaje": "Error en la autenticación: usuario o contraseña incorrectos.", "datos": null }
```
