# Proceso de calidad del panel docente (GA11)

Ajustes al proceso de desarrollo hechos después de la verificación de calidad de la guía 11.

## Secuencia de trabajo

1. **Solicitud**: todo cambio nace de un issue (plantilla «Reporte de error» o solicitud de mejora).
2. **Prueba primero**: se escribe la prueba que demuestra el error o el comportamiento nuevo.
3. **Cambio** en una rama `fix/...` o `feat/...`.
4. **Verificación automática** en GitHub Actions (`calidad-panel-docente.yml`): JUnit + JaCoCo, PMD + CPD, Vitest con cobertura y 22 casos E2E con Playwright.
5. **Revisión** con la plantilla de pull request.
6. **Integración** a `main` solo con todo en verde.

## Umbrales de calidad

| Métrica | Herramienta | Umbral |
|---|---|---|
| Cobertura de líneas del backend | JaCoCo | 90 % o más |
| Cobertura de ramas del backend | JaCoCo | 70 % o más |
| Hallazgos de análisis estático | PMD (quickstart) | 0 sin justificar |
| Código duplicado | CPD (60 tokens) | 0 bloques |
| Casos E2E | Playwright | 100 % aprobados |
| Rendimiento y accesibilidad | Lighthouse | 90 o más |

## Comandos

```
cd ga8-aa1-sistema-integrado/backend && mvn verify pmd:check pmd:cpd-check
cd ga9-pruebas && npm run cobertura && npx playwright test
```
