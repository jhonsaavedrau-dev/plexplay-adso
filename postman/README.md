# Colecciones de Postman

| Archivo | Evidencia | Servicio |
|---|---|---|
| `PLEXPLAY_Autenticacion.postman_collection.json` | GA7-AA5-EV02 | API de registro e inicio de sesión (puerto 8083) |
| `PLEXPLAY_API_Proyecto.postman_collection.json` | GA7-AA5-EV04 | API del panel docente (puerto 8084) |

En Postman: **Import** → elegir el archivo → abrir la colección → **Run** (Collection Runner).
Cada petición tiene pruebas (`pm.test`) que verifican el código HTTP y el contenido de la respuesta.
El login de la colección del proyecto guarda el token en la variable `{{token}}`.

También se puede correr por consola con Newman: `newman run PLEXPLAY_API_Proyecto.postman_collection.json`.
