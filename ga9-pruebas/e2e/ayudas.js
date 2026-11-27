// Funciones comunes de las pruebas E2E.
import { expect } from "@playwright/test";

export const DOCENTE = { usuario: "docente.demo", clave: "Docente2026" };

/** Muestra en la esquina el caso que se está ejecutando (se ve en el video). */
export async function rotulo(page, texto) {
  await page.evaluate((t) => {
    let r = document.getElementById("rotulo-prueba");
    if (!r) {
      r = document.createElement("div");
      r.id = "rotulo-prueba";
      r.style.cssText = "position:fixed;right:12px;bottom:12px;z-index:99999;background:#00324D;color:#fff;" +
        "font:600 15px Calibri,Arial,sans-serif;padding:8px 14px;border-left:6px solid #39A900;border-radius:4px;" +
        "box-shadow:0 2px 8px rgba(0,0,0,.25);pointer-events:none";
      document.body.appendChild(r);
    }
    r.textContent = t;
  }, texto);
}

/** Abre el panel e inicia sesión con el docente de demostración. */
export async function entrar(page, caso) {
  await page.goto("/");
  if (caso) await rotulo(page, caso);
  await page.getByLabel("Usuario").fill(DOCENTE.usuario);
  await page.getByLabel("Contraseña").fill(DOCENTE.clave);
  await page.getByRole("button", { name: "Ingresar" }).click();
  await expect(page.getByRole("heading", { name: "Estudiantes" })).toBeVisible();
  if (caso) await rotulo(page, caso);
}

/** Pausa corta solo cuando se graba el video lento (LENTO=...). */
export const pausa = (page, ms = 900) => (process.env.LENTO ? page.waitForTimeout(ms) : Promise.resolve());
