#!/usr/bin/env sh
# Construye el sistema integrado: front-end React dentro del backend y un solo JAR.
set -e
cd "$(dirname "$0")/frontend"
npm ci
npm run build
cd ../backend
mvn -B package
echo "Listo: backend/target/plexplay-panel-docente-1.0.0.jar"
