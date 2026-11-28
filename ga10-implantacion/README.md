# GA10 · Implantación de PLEX PLAY

Evidencia GA10-220501097-AA5-EV01 (Configuración de servicios, bases de datos y software): el mismo servidor Ubuntu con Apache, MySQL y PHP montado de dos formas.

| Carpeta | Qué hace |
|---|---|
| `comun/` | Base de datos de prueba (`plexplay.sql`), página de inicio y `estado.php`, que consulta MySQL desde Apache. |
| `vm/` | **Virtualización.** Crea una máquina virtual Ubuntu 24.04 con QEMU/KVM, la configura con cloud-init (`user-data.tpl`) y prueba los servicios por SSH y por el puerto reenviado 8080. |
| `contenedores/` | **Contenedores.** `Dockerfile` (Ubuntu 24.04 + Apache + PHP) y `docker-compose.yml` con el servicio `web` y el servicio `db` (MySQL 8.4). |

Se ejecuta en GitHub Actions (`.github/workflows/ga10-vm-contenedores.yml`) porque el equipo de desarrollo tiene la virtualización desactivada en la BIOS. En un equipo con Linux y virtualización activa basta con:

```bash
ga10-implantacion/vm/crear-vm.sh && ga10-implantacion/vm/probar-vm.sh
cd ga10-implantacion/contenedores && docker compose up -d --build --wait && ./probar-contenedores.sh
```

Las contraseñas de este directorio son de prueba y solo sirven para estas máquinas desechables.
