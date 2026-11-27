// Casos CP-016 a CP-018: la API debe aplicar las mismas reglas que el formulario,
// porque cualquiera puede llamarla sin pasar por la pantalla (Postman, app móvil, etc.).
import { test, expect } from "@playwright/test";
import { DOCENTE } from "./ayudas.js";

let token;
test.beforeAll(async ({ request }) => {
  const r = await request.post("/api/auth/login", { data: DOCENTE });
  token = (await r.json()).datos.token;
});

const crear = (request, datos) => request.post("/api/estudiantes", {
  headers: { Authorization: `Bearer ${token}` },
  data: { nombreCompleto: "Mateo Suárez Gil", correo: `mateo.${Date.now()}@ejemplo.co`, fechaNacimiento: "2004-05-01", idGrupo: 1, ...datos },
});

test("CP-016 La API rechaza una fecha de nacimiento futura", async ({ request }) => {
  const r = await crear(request, { fechaNacimiento: "2031-01-01" });
  expect(r.status()).toBe(400);
});

test("CP-017 La API rechaza un correo mal escrito", async ({ request }) => {
  const r = await crear(request, { correo: "mateo@correo" });
  expect(r.status()).toBe(400);
});

test("CP-018 La API rechaza números y símbolos en el nombre", async ({ request }) => {
  const r = await crear(request, { nombreCompleto: "Mateo 3000 <b>" });
  expect(r.status()).toBe(400);
});
