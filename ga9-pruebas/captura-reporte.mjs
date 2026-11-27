// Toma capturas del reporte HTML de Playwright (uso: node captura-reporte.mjs carpetaSalida).
import { chromium } from "@playwright/test";
import path from "node:path";

const salida = process.argv[2] || "resultados";
const navegador = await chromium.launch();
const pagina = await navegador.newPage({ viewport: { width: 1280, height: 900 } });
await pagina.goto("file:///" + path.resolve("reporte-html/index.html").replaceAll("\\", "/"));
await pagina.waitForSelector("text=CP-001");
await pagina.screenshot({ path: path.join(salida, "reporte_html.png"), fullPage: true });
await pagina.getByText("CP-005 Validaciones del formulario de estudiante").first().click();
await pagina.waitForTimeout(1200);
await pagina.screenshot({ path: path.join(salida, "reporte_html_detalle.png"), fullPage: false });
await navegador.close();
console.log("listo");
