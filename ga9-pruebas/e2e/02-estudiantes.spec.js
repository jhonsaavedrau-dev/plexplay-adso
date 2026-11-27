// Casos CP-004 a CP-011: gestión de estudiantes y consulta del progreso.
import { test, expect } from "@playwright/test";
import { entrar, rotulo, pausa } from "./ayudas.js";

const NUEVO = { nombre: "Valentina Ortiz Rangel", correo: "valentina.ortiz@ejemplo.co", fecha: "2004-08-15", grupo: "Inglés A1 - Grupo 1" };

async function abrirFormulario(page) {
  await page.getByRole("button", { name: "+ Registrar estudiante" }).click();
  await expect(page.getByRole("heading", { name: "Registrar estudiante" })).toBeVisible();
}

test.describe.serial("Estudiantes", () => {
  test("CP-004 Registrar un estudiante con datos válidos", async ({ page }) => {
    await entrar(page, "CP-004 · Registrar estudiante");
    await abrirFormulario(page);
    await page.getByLabel("Nombre completo").fill(NUEVO.nombre);
    await page.getByLabel("Correo").fill(NUEVO.correo);
    await page.getByLabel("Fecha de nacimiento").fill(NUEVO.fecha);
    await page.locator("#idGrupo").selectOption({ label: NUEVO.grupo });
    await pausa(page);
    await page.getByRole("button", { name: "Guardar" }).click();
    await expect(page.locator(".aviso.exito")).toContainText(`${NUEVO.nombre} registrado(a) correctamente.`);
    await expect(page.getByRole("row", { name: new RegExp(NUEVO.nombre) })).toBeVisible();
    await pausa(page);
  });

  test("CP-005 Validaciones del formulario de estudiante", async ({ page }) => {
    await entrar(page, "CP-005 · Validaciones del formulario");
    await abrirFormulario(page);
    await page.getByLabel("Nombre completo").fill("Pedro");          // sin apellido
    await page.getByLabel("Correo").fill("pedro@correo");             // sin dominio
    await page.getByLabel("Fecha de nacimiento").fill("2031-01-01");  // fecha futura
    await page.getByRole("button", { name: "Guardar" }).click();      // sin grupo
    await expect(page.getByText("Escribe nombre y apellido, solo con letras.")).toBeVisible();
    await expect(page.getByText("Escribe un correo válido.")).toBeVisible();
    await expect(page.getByText("La fecha debe estar en el pasado.")).toBeVisible();
    await expect(page.getByText("Elige un grupo.")).toBeVisible();
    await page.getByLabel("Nombre completo").fill("Pedro 3000 <script>");
    await page.getByRole("button", { name: "Guardar" }).click();
    await expect(page.getByText("Escribe nombre y apellido, solo con letras.")).toBeVisible();
    await pausa(page, 1500);
  });

  test("CP-006 No permite repetir el correo de otro estudiante", async ({ page }) => {
    await entrar(page, "CP-006 · Correo repetido");
    await abrirFormulario(page);
    await page.getByLabel("Nombre completo").fill("Laura Méndez Pérez");
    await page.getByLabel("Correo").fill("laura.mendez@ejemplo.co");
    await page.getByLabel("Fecha de nacimiento").fill("2004-03-12");
    await page.locator("#idGrupo").selectOption({ index: 1 });
    await page.getByRole("button", { name: "Guardar" }).click();
    await expect(page.getByRole("alert")).toContainText("ya pertenece a otro estudiante");
    await pausa(page);
  });

  test("CP-007 Editar un estudiante", async ({ page }) => {
    await entrar(page, "CP-007 · Editar estudiante");
    await page.getByRole("row", { name: new RegExp(NUEVO.nombre) }).getByRole("button", { name: "Editar" }).click();
    await expect(page.getByRole("heading", { name: "Editar estudiante" })).toBeVisible();
    await expect(page.getByLabel("Correo")).toHaveValue(NUEVO.correo);
    await page.locator("#idGrupo").selectOption({ label: "Francés A1 - Grupo 1" });
    await pausa(page);
    await page.getByRole("button", { name: "Guardar" }).click();
    await expect(page.locator(".aviso.exito")).toContainText("actualizado(a) correctamente");
    await expect(page.getByRole("row", { name: new RegExp(NUEVO.nombre) })).toContainText("Francés A1 - Grupo 1");
    await pausa(page);
  });

  test("CP-008 Filtrar estudiantes por grupo", async ({ page }) => {
    await entrar(page, "CP-008 · Filtrar por grupo");
    await page.locator("#filtro-grupo").selectOption({ label: "Francés B1 - Grupo 2" });
    await expect(page.getByText("1 estudiante(s)")).toBeVisible();
    await expect(page.getByRole("row", { name: /Sofía Carvajal/ })).toBeVisible();
    await pausa(page);
  });

  test("CP-009 Buscar estudiantes por nombre o correo", async ({ page }) => {
    await entrar(page, "CP-009 · Buscar estudiante");
    await page.getByLabel("Buscar").fill("rozo");
    await expect(page.getByText("1 estudiante(s)")).toBeVisible();
    await expect(page.getByRole("row", { name: /Kevin Rozo/ })).toBeVisible();
    await page.getByLabel("Buscar").fill("zzzz");
    await expect(page.getByText("No hay estudiantes con ese filtro.")).toBeVisible();
    await pausa(page);
  });

  test("CP-010 Consultar el progreso de un estudiante", async ({ page }) => {
    await entrar(page, "CP-010 · Progreso del estudiante");
    await page.getByRole("button", { name: "Laura Méndez Ruiz" }).click();
    await expect(page.getByRole("heading", { name: "Laura Méndez Ruiz" })).toBeVisible();
    await expect(page.getByText("Historial de intentos")).toBeVisible();
    await expect(page.locator("table tbody tr")).toHaveCount(3);
    await expect(page.locator(".estado.bien").first()).toHaveText("Aprobada");
    await rotulo(page, "CP-010 · Progreso del estudiante");
    await pausa(page, 1500);
    await page.getByRole("button", { name: "‹ Volver a la lista" }).click();
    await expect(page.getByRole("heading", { name: "Estudiantes" })).toBeVisible();
  });

  test("CP-011 Eliminar un estudiante", async ({ page }) => {
    await entrar(page, "CP-011 · Eliminar estudiante");
    page.once("dialog", (d) => d.accept()); // confirma la pregunta de eliminar
    await page.getByRole("row", { name: new RegExp(NUEVO.nombre) }).getByRole("button", { name: "Eliminar" }).click();
    await expect(page.locator(".aviso.exito")).toContainText(`${NUEVO.nombre} eliminado(a).`);
    await expect(page.getByRole("row", { name: new RegExp(NUEVO.nombre) })).toHaveCount(0);
    await pausa(page);
  });
});
