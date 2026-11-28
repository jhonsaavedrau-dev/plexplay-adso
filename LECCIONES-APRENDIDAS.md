# Lecciones aprendidas en la verificación del panel docente (GA9 a GA11)

| ID | Situación | Lección | Acción |
|---|---|---|---|
| LA-01 | La medición dio números iguales antes y después | Un resultado idéntico es sospechoso: `mvn -q` ocultó que el JAR estaba en uso | Detener la app antes de compilar y no usar `-q` al medir |
| LA-02 | PMD no encontró nada | El conjunto de reglas por defecto está casi vacío | Reglas `quickstart` fijas en el `pom.xml` |
| LA-03 | PMD falló al analizar | PMD 7.7 no soporta Java 25 | PMD 7.17 como dependencia del complemento |
| LA-04 | Una prueba nueva falló | La prueba también puede estar equivocada | Leer las validaciones y Swagger antes de escribir la prueba |
| LA-05 | La API aceptaba `mateo@correo` (GA9) | `@Email` no exige un dominio con punto | `@Pattern` y una prueba por cada regla del negocio |
| LA-06 | Los scripts no corrían en Linux (GA10) | Git en Windows no guarda el permiso de ejecución | `git update-index --chmod=+x` y probar en CI |
| LA-07 | Lighthouse bajó el SEO a 90 | Los detalles pequeños también se miden | Lighthouse en la lista de verificación |
| LA-08 | Líneas al 86 %, ramas al 56 % | La cobertura de líneas esconde decisiones sin probar | Umbral de ramas (70 %) en el flujo de CI |
| LA-09 | Componente visual con 27,5 % de cobertura | Medir revela lo que no se ve | Testing Library en el siguiente incremento |

LA-01, LA-02, LA-03 y LA-08 ya están automatizadas en `.github/workflows/calidad-panel-docente.yml`.
