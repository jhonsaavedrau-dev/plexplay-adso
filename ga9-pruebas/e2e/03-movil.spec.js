// Caso CP-015: el panel se puede usar en la pantalla de un celular.
import { test, expect } from "@playwright/test";
import { entrar, pausa } from "./ayudas.js";

test("CP-015 El panel se adapta a la pantalla de un celular", async ({ page }) => {
  await entrar(page, "CP-015 · Vista en celular");
  await expect(page.getByRole("button", { name: "+ Registrar estudiante" })).toBeVisible();
  await expect(page.locator("table")).toBeVisible();
  // la página no debe desbordarse a lo ancho (la tabla tiene su propio desplazamiento)
  const desborde = await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth);
  expect(desborde).toBeLessThanOrEqual(1);
  await pausa(page, 1500);
});
