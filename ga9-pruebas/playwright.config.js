// Configuración de Playwright para las pruebas de extremo a extremo (E2E)
// del panel docente de PLEX PLAY (sistema integrado de GA8-AA1).
import { defineConfig, devices } from "@playwright/test";

const JAR = "../ga8-aa1-sistema-integrado/backend/target/plexplay-panel-docente-1.0.0.jar";

export default defineConfig({
  testDir: "./e2e",
  workers: 1,               // una sola base de datos en memoria: las pruebas van en orden
  fullyParallel: false,
  retries: 0,
  timeout: 30_000,
  reporter: [["list"], ["html", { outputFolder: "reporte-html", open: "never" }], ["json", { outputFile: "resultados/e2e.json" }]],
  use: {
    baseURL: "http://localhost:8084",
    locale: "es-CO",
    screenshot: "on",
    video: { mode: "on", size: { width: 1280, height: 720 } },
    trace: "retain-on-failure",
    launchOptions: { slowMo: Number(process.env.LENTO || 0) },
  },
  // Playwright enciende la aplicación antes de probar y la apaga al terminar
  webServer: {
    command: `java -jar ${JAR}`,
    url: "http://localhost:8084/",
    reuseExistingServer: false,
    timeout: 90_000,
  },
  projects: [
    { name: "escritorio", use: { ...devices["Desktop Chrome"], viewport: { width: 1280, height: 720 } }, testIgnore: /movil/ },
    { name: "movil", use: { ...devices["Pixel 5"] }, testMatch: /movil/ },
  ],
});
