# GA7-220501096-AA5-EV01 · Diseño y desarrollo de servicios web - caso

Servicio web REST de **registro e inicio de sesión** para los docentes de PLEX PLAY, hecho
con Spring Boot 3.5. Recibe un usuario y una contraseña: si la autenticación es correcta
responde «Autenticación satisfactoria»; si no, «Error en la autenticación».

## Diseño

```
Cliente (Postman / app)  ──JSON──▶  AutenticacionControlador   (capa web, códigos HTTP)
                                         │
                                         ▼
                                   AutenticacionServicio      (reglas: BCrypt, bloqueo)
                                         │
                                         ▼
                                   UsuarioRepositorio (JPA) ──▶ H2 / PostgreSQL
```

- `dto/Peticiones.java`: los cuerpos JSON con sus validaciones (Bean Validation).
- `controlador/ManejadorErrores.java`: convierte los errores de validación en respuestas 400 con el error de cada campo.
- Los endpoints y ejemplos están en [ENDPOINTS.md](ENDPOINTS.md).

## Seguridad

- Contraseñas con **BCrypt** (nunca en texto plano).
- Mismo mensaje si el usuario no existe o si la clave está mal (no revela qué usuarios existen).
- Bloqueo de 5 minutos tras 5 intentos fallidos seguidos.

## Cómo ejecutarlo

```
mvn test               # 6 pruebas
mvn spring-boot:run    # http://localhost:8083
```

La colección de Postman para probarlo está en la evidencia AA5-EV02.

Jhon Alexander Saavedra Badillo · Ficha 3186664
