# GA7-220501096-AA5-EV03 · Diseño y desarrollo de servicios web - proyecto

API REST del **panel docente de PLEX PLAY**: los servicios que necesita el software para
gestionar grupos, estudiantes, lecciones, intentos y el progreso de cada estudiante, con
inicio de sesión por token. Está hecha con Spring Boot 3.5 y documentada con OpenAPI 3.

## Diseño

```
Cliente (Postman, app React)
   │  JSON + Authorization: Bearer <token>
   ▼
FiltroToken ──▶ controladores REST ──▶ PanelServicio / AutenticacionServicio ──▶ repositorios JPA ──▶ base de datos
   (401)         (códigos HTTP)          (reglas del negocio)                     (Spring Data)        (H2 / PostgreSQL)
```

- **Recursos**: `/api/grupos`, `/api/estudiantes`, `/api/lecciones`, `/api/intentos` y sus rutas de progreso.
- **Verbos REST**: GET consulta, POST crea, PUT actualiza, DELETE elimina.
- **Errores**: `ManejadorErrores` responde 400, 404 o 409 con un mensaje claro y el error de cada campo.
- **Seguridad**: contraseñas con BCrypt; token aleatorio de 32 bytes guardado como SHA-256; vence en 8 horas; se invalida al cerrar sesión; bloqueo tras 5 intentos fallidos.

## Documentación de los servicios

- [ENDPOINTS.md](ENDPOINTS.md): tabla con todos los servicios, sus datos y sus códigos de respuesta.
- Swagger UI en `http://localhost:8084/swagger-ui.html`: describe y permite probar cada servicio.

## Cómo ejecutarlo

```
mvn test               # 6 pruebas de integración con MockMvc
mvn spring-boot:run    # http://localhost:8084
```

La colección de Postman con 31 peticiones de prueba está en `../postman/`.

Jhon Alexander Saavedra Badillo · Ficha 3186664
