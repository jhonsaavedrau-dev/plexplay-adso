/**
 * Cliente de la API del panel docente (GA7-AA5-EV03).
 * Centraliza la URL base, el token y el manejo de errores para que los
 * componentes solo llamen funciones como api.estudiantes().
 */
// Integrado: el front-end lo sirve el mismo backend, así que las rutas son relativas ("").
// En desarrollo (npm run dev) Vite reenvía /api al backend (ver vite.config.js).
const URL_BASE = import.meta.env.VITE_API_URL ?? "";
const CLAVE_TOKEN = "plexplay.panel.token";

/** Error con el código HTTP y los errores por campo que devuelve la API. */
export class ErrorApi extends Error {
  constructor(mensaje, estado, campos) {
    super(mensaje);
    this.estado = estado;
    this.campos = campos || {};
  }
}

export const sesion = {
  token: () => sessionStorage.getItem(CLAVE_TOKEN),
  guardar: (token) => sessionStorage.setItem(CLAVE_TOKEN, token),
  borrar: () => sessionStorage.removeItem(CLAVE_TOKEN),
};

/** Hace una petición y devuelve `datos`; si la API responde error lanza ErrorApi. */
async function pedir(metodo, ruta, cuerpo) {
  const encabezados = { "Content-Type": "application/json" };
  const token = sesion.token();
  if (token) encabezados.Authorization = `Bearer ${token}`;
  let respuesta;
  try {
    respuesta = await fetch(URL_BASE + ruta, {
      method: metodo,
      headers: encabezados,
      body: cuerpo ? JSON.stringify(cuerpo) : undefined,
    });
  } catch {
    throw new ErrorApi("No hay conexión con la API. Revisa que esté encendida en " + URL_BASE + ".", 0);
  }
  const json = await respuesta.json().catch(() => ({}));
  if (!respuesta.ok) {
    if (respuesta.status === 401 && ruta !== "/api/auth/login") sesion.borrar();
    const campos = json.datos && typeof json.datos === "object" ? json.datos : {};
    throw new ErrorApi(json.mensaje || "Error " + respuesta.status, respuesta.status, campos);
  }
  return json.datos;
}

export const api = {
  login: (usuario, clave) => pedir("POST", "/api/auth/login", { usuario, clave }),
  salir: () => pedir("POST", "/api/auth/salir"),
  yo: () => pedir("GET", "/api/auth/yo"),
  grupos: () => pedir("GET", "/api/grupos"),
  estudiantes: (idGrupo) => pedir("GET", "/api/estudiantes" + (idGrupo ? `?grupo=${idGrupo}` : "")),
  crearEstudiante: (datos) => pedir("POST", "/api/estudiantes", datos),
  actualizarEstudiante: (id, datos) => pedir("PUT", `/api/estudiantes/${id}`, datos),
  eliminarEstudiante: (id) => pedir("DELETE", `/api/estudiantes/${id}`),
  progreso: (idEstudiante) => pedir("GET", `/api/estudiantes/${idEstudiante}/progreso`),
  intentos: (idEstudiante) => pedir("GET", `/api/estudiantes/${idEstudiante}/intentos`),
};
