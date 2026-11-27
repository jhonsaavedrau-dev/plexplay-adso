# GA8-220501096-AA1 · Sistema integrado del panel docente de PLEX PLAY

Los módulos construidos en la guía 7 integrados en una sola aplicación web:

| Módulo | Origen | Dónde queda |
|---|---|---|
| Autenticación (registro, login, token) | GA7-AA5-EV01 / EV03 | `backend` · `/api/auth` |
| Grupos, estudiantes, lecciones, intentos y progreso | GA7-AA3, GA7-AA5-EV03 | `backend` · `/api/...` |
| Front-end web del docente | GA7-AA4-EV03 | `frontend` → se compila dentro del backend y se sirve en `/` |
| App móvil Android | GA8-AA2-EV02 | consume la misma API |

## Construir y ejecutar

Requisitos: Java 17 o superior, Maven 3.9 y Node.js 18 o superior.

```
construir.bat            (Windows)   ·   ./construir.sh   (Linux/macOS)
java -jar backend/target/plexplay-panel-docente-1.0.0.jar
```

| URL | Qué hay |
|---|---|
| http://localhost:8084/ | Panel docente web (usuario `docente.demo`, clave `Docente2026`) |
| http://localhost:8084/swagger-ui.html | Documentación de la API |
| http://localhost:8084/api/... | Servicios REST (con token) |

## Ambientes

| Ambiente | Base de datos | Cómo se activa |
|---|---|---|
| Desarrollo | H2 en memoria (modo PostgreSQL) con datos de ejemplo | por defecto |
| Pruebas | H2 en memoria nueva por cada prueba (JUnit + MockMvc) | `mvn test` |
| Producción | PostgreSQL (Supabase) | `SPRING_PROFILES_ACTIVE=postgres` y `PLX_DB_URL`, `PLX_DB_USUARIO`, `PLX_DB_CLAVE` |

En producción no se crea el docente de demostración y las credenciales solo llegan por variables de entorno.

Jhon Alexander Saavedra Badillo · Ficha 3186664
