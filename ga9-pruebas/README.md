# GA9-220501096 · Pruebas de software del panel docente de PLEX PLAY

Pruebas del sistema integrado de GA8-AA1 (`../ga8-aa1-sistema-integrado`).

| Nivel | Herramienta | Dónde | Comando |
|---|---|---|---|
| Unitarias (front-end) | Vitest 3.2 | `unitarias/` | `npm run unitarias` |
| Integración (API) | JUnit 5 + MockMvc | `../ga8-aa1-sistema-integrado/backend/src/test` | `mvn test` |
| API (funcional) | Postman / Newman | `../postman` | `newman run ../postman/PLEXPLAY_API_Proyecto.postman_collection.json` |
| Extremo a extremo (E2E) | Playwright 1.57 (Chromium) | `e2e/` | `npm run e2e` |
| Carga | autocannon 8 | `carga/` | `npm run carga` (con la app encendida) |

## Ejecutar

```
npm install
npx playwright install chromium
npm run unitarias
npm run e2e          # Playwright enciende el JAR solo; deja video y captura de cada caso
npm run reporte      # abre el reporte HTML
```

Para grabar el video en cámara lenta: `LENTO=1 npx playwright test`.

## Ciclos de prueba

| Ciclo | Resultado |
|---|---|
| 1 (`resultados/ciclo1`) | 2 defectos: **DEF-001** el formulario aceptaba la fecha de hoy como nacimiento (zona horaria UTC-5); **DEF-002** la API aceptaba correos sin extensión (`mateo@correo`). **OBS-01**: ~1 % de conexiones cortadas en la carga (Tomcat cerraba cada conexión a las 100 peticiones). |
| 2 (`resultados/ciclo2`) | Corregidos y re-probados: 10/10 unitarias, 6/6 JUnit, 31 peticiones y 47 verificaciones en Newman, 18/18 E2E, carga sin errores. |

Jhon Alexander Saavedra Badillo · Ficha 3186664
