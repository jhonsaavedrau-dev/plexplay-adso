## Qué cambia y por qué

Cierra #

## Lista de verificación (definición de terminado)

- [ ] El cambio tiene una prueba que falla sin él y pasa con él.
- [ ] `mvn verify` en verde y cobertura sobre el umbral (líneas 90 %, ramas 70 %).
- [ ] `mvn pmd:check pmd:cpd-check` sin hallazgos nuevos (o justificados en el código).
- [ ] Pruebas unitarias y E2E en verde en GitHub Actions.
- [ ] Manual técnico o de usuario actualizado si cambió algo visible.
- [ ] Revisado por una segunda persona (o con la lista de revisión de código).
