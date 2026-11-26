# GA7-220501096-AA2-EV02 · Módulos de software codificados y probados (Servlets y JSP)

El módulo **Panel docente** de PLEX PLAY llevado a la web: el docente inicia sesión y
gestiona a sus estudiantes desde el navegador. Está hecho con **servlets, JSP y formularios
HTML** sobre un Tomcat 10.1 embebido, y reutiliza la capa JDBC de la evidencia AA2-EV01.

## Qué pide la guía y dónde está

| Requisito | Dónde se cumple |
|---|---|
| Formularios HTML con servlets | `login.jsp` → `LoginServlet`; `formulario.jsp` → `EstudianteServlet` |
| Método GET | `LoginServlet.doGet` (muestra el ingreso) y `EstudianteServlet.doGet` (lista, filtro por grupo `?grupo=`, búsqueda `?q=`, formulario `?accion=editar&id=`) |
| Método POST | `LoginServlet.doPost` (autentica) y `EstudianteServlet.doPost` (registrar, actualizar, eliminar) |
| Elementos de JSP | directivas `page`, `taglib` e `include`; declaración `<%! %>`; expresión `<%= %>`; comentarios `<%-- --%>`; lenguaje de expresión `${}`; etiquetas JSTL `c:forEach`, `c:if`, `c:out`, `c:set` |
| Herramientas de versionamiento | repositorio Git, ver `REPOSITORIO.txt` |

## Seguridad aplicada

- Contraseñas del docente con PBKDF2 (120.000 iteraciones y sal aleatoria), nunca en texto plano.
- Filtro `SesionFiltro`: sin sesión no se entra a `/estudiantes`.
- Token CSRF en todos los formularios POST (sin token responde 403).
- Cambio de sesión al iniciar sesión (evita la fijación de sesión).
- `c:out` escapa el texto que escribe el usuario (evita XSS) y las consultas usan `PreparedStatement`.
- Patrón Post/Redirect/Get: recargar la página no repite una operación.

## Cómo ejecutarlo

Requiere Java 17 o superior y Maven.

```
mvn compile exec:java
```

Abrir http://localhost:8080 e ingresar con la cuenta de demostración
`docente@plexplay.demo` / `Docente2026`. El puerto se cambia con la variable `PUERTO`.

Jhon Alexander Saavedra Badillo · Ficha 3186664
