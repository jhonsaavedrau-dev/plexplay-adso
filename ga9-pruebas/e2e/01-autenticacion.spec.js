// Casos CP-001 a CP-003 y CP-012 a CP-014: inicio y cierre de sesión.
import { test, expect } from "@playwright/test";
import { DOCENTE, entrar, rotulo, pausa } from "./ayudas.js";

test.describe("Autenticación", () => {
  test("CP-001 Inicio de sesión con datos correctos", async ({ page }) => {
    await entrar(page, "CP-001 · Inicio de sesión correcto");
    await expect(page.getByText("Hola, ")).toBeVisible();
    await pausa(page);
  });

  test("CP-002 Inicio de sesión con contraseña incorrecta", async ({ page }) => {
    await page.goto("/");
    await rotulo(page, "CP-002 · Contraseña incorrecta");
    await page.getByLabel("Usuario").fill(DOCENTE.usuario);
    await page.getByLabel("Contraseña").fill("ClaveMala123");
    await page.getByRole("button", { name: "Ingresar" }).click();
    await expect(page.getByRole("alert")).toContainText("usuario o contraseña incorrectos");
    await expect(page.getByLabel("Contraseña")).toHaveValue(""); // la clave se borra por seguridad
    await pausa(page);
  });

  test("CP-003 Inicio de sesión con campos vacíos", async ({ page }) => {
    await page.goto("/");
    await rotulo(page, "CP-003 · Campos vacíos");
    await page.getByRole("button", { name: "Ingresar" }).click();
    await expect(page.getByRole("alert")).toHaveText("Escribe tu usuario y tu contraseña.");
    await pausa(page);
  });

  test("CP-012 Cerrar sesión invalida el token", async ({ page }) => {
    await entrar(page, "CP-012 · Cerrar sesión");
    const token = await page.evaluate(() => sessionStorage.getItem("plexplay.panel.token"));
    await page.getByRole("button", { name: "Salir" }).click();
    await expect(page.getByRole("heading", { name: "Ingresar" })).toBeVisible();
    const r = await page.request.get("/api/auth/yo", { headers: { Authorization: `Bearer ${token}` } });
    expect(r.status()).toBe(401);
    await pausa(page);
  });

  test("CP-013 La sesión se mantiene al recargar la página", async ({ page }) => {
    await entrar(page, "CP-013 · Sesión al recargar");
    await page.reload();
    await expect(page.getByRole("heading", { name: "Estudiantes" })).toBeVisible();
    await rotulo(page, "CP-013 · Sesión al recargar");
    await pausa(page);
  });

  test("CP-014 La API rechaza peticiones sin token", async ({ request }) => {
    const sinToken = await request.get("/api/estudiantes");
    expect(sinToken.status()).toBe(401);
    const tokenFalso = await request.get("/api/estudiantes", { headers: { Authorization: "Bearer abc123" } });
    expect(tokenFalso.status()).toBe(401);
  });
});
