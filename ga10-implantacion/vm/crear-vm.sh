#!/usr/bin/env bash
# Crea y arranca una máquina virtual Ubuntu 24.04 con QEMU/KVM y la configura con cloud-init.
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p trabajo && cd trabajo
IMG=noble-server-cloudimg-amd64.img
[ -f "$IMG" ] || wget -q "https://cloud-images.ubuntu.com/noble/current/$IMG"
qemu-img create -f qcow2 -F qcow2 -b "$IMG" disco-vm.qcow2 12G
[ -f llave ] || ssh-keygen -q -t ed25519 -N "" -f llave
sed -e "s|__SSH_KEY__|$(cat llave.pub)|" \
    -e "s|__SQL_B64__|$(base64 -w0 ../../comun/plexplay.sql)|" \
    -e "s|__PHP_B64__|$(base64 -w0 ../../comun/estado.php)|" \
    -e "s|__HTML_B64__|$(base64 -w0 ../../comun/index.html)|" ../user-data.tpl > user-data
printf "instance-id: plexplay-vm\nlocal-hostname: plexplay-vm\n" > meta-data
cloud-localds semilla.iso user-data meta-data
ACEL="-accel tcg"; [ -w /dev/kvm ] && ACEL="-enable-kvm -cpu host"
echo "Aceleración: $ACEL"
qemu-system-x86_64 $ACEL -m 2048 -smp 2 -name plexplay-vm \
  -drive file=disco-vm.qcow2,if=virtio -drive file=semilla.iso,if=virtio,format=raw \
  -nic user,model=virtio,hostfwd=tcp::2222-:22,hostfwd=tcp::8080-:80 \
  -display none -serial file:consola-vm.log -daemonize -pidfile qemu.pid
echo "VM arrancada (PID $(cat qemu.pid)). Esperando cloud-init..."
SSH="ssh -i llave -p 2222 -o StrictHostKeyChecking=no -o UserKnownHostsFile=/dev/null -o LogLevel=ERROR jhon@127.0.0.1"
for i in $(seq 1 90); do $SSH test -f /var/log/plexplay-listo 2>/dev/null && break; sleep 10; done
$SSH test -f /var/log/plexplay-listo && echo "cloud-init terminó en ~$((i*10)) s"
