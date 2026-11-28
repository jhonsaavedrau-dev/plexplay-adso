#!/usr/bin/env bash
# Prueba que la VM tiene Apache, MySQL y PHP funcionando.
set -uo pipefail
cd "$(dirname "$0")/trabajo"
SSH="ssh -i llave -p 2222 -o StrictHostKeyChecking=no -o UserKnownHostsFile=/dev/null -o LogLevel=ERROR jhon@127.0.0.1"
p(){ echo; echo "\$ $*"; }
p "lsb_release -a (dentro de la VM)"; $SSH lsb_release -a 2>/dev/null
p "hostnamectl"; $SSH hostnamectl | grep -E "Static hostname|Operating|Kernel|Virtualization|Architecture"
p "systemctl is-active apache2 mysql"; $SSH systemctl is-active apache2 mysql
p "apache2 -v"; $SSH apache2 -v
p "mysql --version"; $SSH mysql --version
p "sudo ss -tlnp | grep -E ':80|:3306'"; $SSH "sudo ss -tlnp | grep -E ':80 |:3306 '"
p "sudo mysql -e 'SELECT * FROM plexplay.nivel'"; $SSH "sudo mysql -t -e 'SELECT * FROM plexplay.nivel'"
p "curl -I http://localhost:8080/   (desde el anfitrión, puerto reenviado al 80 de la VM)"; curl -sI http://localhost:8080/ | head -6
p "curl http://localhost:8080/estado.php"; curl -s http://localhost:8080/estado.php | sed 's/<[^>]*>/ /g; s/  */ /g'; echo
