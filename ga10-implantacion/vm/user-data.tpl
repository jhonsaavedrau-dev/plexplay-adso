#cloud-config
# Configuración inicial de la máquina virtual Ubuntu (GA10-AA5).
hostname: plexplay-vm
timezone: America/Bogota
users:
  - name: jhon
    groups: [sudo]
    shell: /bin/bash
    sudo: "ALL=(ALL) NOPASSWD:ALL"
    ssh_authorized_keys:
      - __SSH_KEY__
package_update: true
packages: [apache2, mysql-server, php, libapache2-mod-php, php-mysql]
write_files:
  - path: /root/plexplay.sql
    encoding: b64
    content: __SQL_B64__
  - path: /var/www/html/estado.php
    encoding: b64
    content: __PHP_B64__
  - path: /root/index.html
    encoding: b64
    content: __HTML_B64__
runcmd:
  - cp /root/index.html /var/www/html/index.html
  - systemctl enable --now apache2 mysql
  - mysql < /root/plexplay.sql
  - echo "plexplay-listo" > /var/log/plexplay-listo
