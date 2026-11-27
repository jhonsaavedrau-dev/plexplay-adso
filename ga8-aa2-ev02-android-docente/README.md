# GA8-220501096-AA2-EV02 · APK: módulos móviles del panel docente

App Android nativa (Java) del **panel docente de PLEX PLAY**. Consume la misma API REST que
usa el front-end web (GA7-AA5-EV03): el docente inicia sesión, filtra a sus estudiantes por
grupo, ve el progreso de cada uno y registra estudiantes nuevos.

## Capas y paquetes

```
co.plexplay.docente
├── ui/       LoginActivity, EstudiantesActivity, DetalleActivity, RegistroActivity   (presentación)
├── datos/    ClienteApi (HTTP + token), ConvertidorJson                               (acceso a datos)
├── modelo/   Grupo, Estudiante, Progreso, Intento                                     (dominio)
└── util/     Validaciones                                                             (reglas de entrada)
```

Patrones: **Singleton** (ClienteApi), **Repositorio** (ClienteApi esconde la API a las pantallas),
**Adapter** (AdaptadorEstudiantes para el ListView) y **Callback/Observer** (respuesta asíncrona
de la red al hilo de la interfaz).

Librerías: solo el SDK de Android (`HttpURLConnection`, `org.json`, `java.util.concurrent`).
Pruebas: JUnit 4 (`gradle testDebugUnitTest`, 6 pruebas de validaciones y conversión JSON).

## Ejecutar

1. Encender la API: `ga7-aa5-ev03-api-proyecto` → `mvn spring-boot:run` (puerto 8084).
2. Instalar `entregables/PlexPlayDocente-1.0.0.apk` en el emulador (Android 8.0 o superior).
3. Ingresar con `docente.demo` / `Docente2026`.

El emulador llega al computador por `10.0.2.2`. Para un celular real se compila con
`PLX_API_URL=https://<servidor>`; el tráfico sin cifrar solo se permite hacia 10.0.2.2.

Jhon Alexander Saavedra Badillo · Ficha 3186664
