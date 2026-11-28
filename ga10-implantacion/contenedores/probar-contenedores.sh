#!/usr/bin/env bash
# Prueba que los contenedores de Apache y MySQL funcionan.
set -uo pipefail
cd "$(dirname "$0")"
p(){ echo; echo "\$ $*"; }
p "docker compose ps"; docker compose ps --format "table {{.Name}}\t{{.Image}}\t{{.Status}}\t{{.Ports}}"
p "docker images"; docker images --format "table {{.Repository}}\t{{.Tag}}\t{{.Size}}" | grep -E "REPOSITORY|plexplay|mysql"
p "docker exec plexplay-web cat /etc/os-release | head -2"; docker exec plexplay-web sh -c "head -2 /etc/os-release"
p "docker exec plexplay-web apache2 -v"; docker exec plexplay-web apache2 -v
p "docker exec plexplay-db mysql --version"; docker exec plexplay-db mysql --version
p "docker exec plexplay-db mysql -uplexplay -p*** -t -e 'SELECT * FROM plexplay.nivel'"; docker exec plexplay-db mysql -uplexplay -pPlexplay2026 -t -e 'SELECT * FROM plexplay.nivel' 2>/dev/null
p "curl -I http://localhost:8081/"; curl -sI http://localhost:8081/ | head -6
p "curl http://localhost:8081/estado.php"; curl -s http://localhost:8081/estado.php | sed 's/<[^>]*>/ /g; s/  */ /g'; echo
p "docker network inspect plexplay_default (contenedores conectados)"; docker network inspect plexplay_default --format '{{range .Containers}}{{.Name}} {{.IPv4Address}}{{"\n"}}{{end}}'
