import { useState } from "react";
import { api, sesion } from "../servicios/api.js";
import Mensaje from "../componentes/Mensaje.jsx";

/** Pantalla de inicio de sesión. Al entrar guarda el token y avisa a <App />. */
export default function Login({ alEntrar }) {
  const [usuario, setUsuario] = useState("");
  const [clave, setClave] = useState("");
  const [error, setError] = useState("");
  const [ocupado, setOcupado] = useState(false);

  const entrar = async (evento) => {
    evento.preventDefault();
    if (!usuario.trim() || !clave) {
      setError("Escribe tu usuario y tu contraseña.");
      return;
    }
    setOcupado(true);
    setError("");
    try {
      const datos = await api.login(usuario.trim(), clave);
      sesion.guardar(datos.token);
      alEntrar({ usuario: usuario.trim().toLowerCase(), nombre: datos.nombre });
    } catch (e) {
      setError(e.message);
      setClave("");
    } finally {
      setOcupado(false);
    }
  };

  return (
    <main className="acceso">
      <form className="tarjeta login" onSubmit={entrar} noValidate>
        <div className="marca oscura"><span className="logo">P</span> PLEX PLAY <small>Panel docente</small></div>
        <h1>Ingresar</h1>
        <Mensaje tipo="error" texto={error} />
        <label htmlFor="usuario">Usuario</label>
        <input id="usuario" value={usuario} onChange={(e) => setUsuario(e.target.value)} autoComplete="username" />
        <label htmlFor="clave">Contraseña</label>
        <input id="clave" type="password" value={clave} onChange={(e) => setClave(e.target.value)} autoComplete="current-password" />
        <button type="submit" className="boton bloque" disabled={ocupado}>{ocupado ? "Ingresando…" : "Ingresar"}</button>
        <p className="nota">Se conecta a la API del proyecto (GA7-AA5-EV03).</p>
      </form>
    </main>
  );
}
