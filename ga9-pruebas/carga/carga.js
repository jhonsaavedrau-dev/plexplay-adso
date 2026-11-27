// Prueba de carga (rendimiento) con autocannon: simula docentes consultando la API a la vez.
// Uso: con la aplicación encendida en el puerto 8084 →  node carga/carga.js
import autocannon from "autocannon";
import fs from "node:fs";

const BASE = process.env.BASE || "http://localhost:8084";
const login = await fetch(`${BASE}/api/auth/login`, {
  method: "POST", headers: { "Content-Type": "application/json" },
  body: JSON.stringify({ usuario: "docente.demo", clave: "Docente2026" }),
});
const token = (await login.json()).datos.token;

// Escenarios: misma duración, cada vez más usuarios simultáneos
const escenarios = [10, 25, 50];
const resultados = [];
for (const conexiones of escenarios) {
  const r = await autocannon({
    url: BASE,
    connections: conexiones,
    duration: 15,
    headers: { Authorization: `Bearer ${token}` },
    requests: [
      { method: "GET", path: "/api/estudiantes" },
      { method: "GET", path: "/api/lecciones" },
      { method: "GET", path: "/api/estudiantes/1/progreso" },
    ],
  });
  const fila = {
    conexiones,
    peticiones: r.requests.total,
    porSegundo: Math.round(r.requests.average),
    latenciaPromedioMs: r.latency.average,
    latenciaP99Ms: r.latency.p99,
    errores: r.errors + r.non2xx,
  };
  resultados.push(fila);
  console.log(fila);
}
fs.mkdirSync("resultados", { recursive: true });
fs.writeFileSync("resultados/carga.json", JSON.stringify(resultados, null, 2));
