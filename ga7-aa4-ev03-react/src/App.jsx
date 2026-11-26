import { useEffect, useState } from "react";
import { api, sesion } from "./servicios/api.js";
import BarraNavegacion from "./componentes/BarraNavegacion.jsx";
import Login from "./paginas/Login.jsx";
import Estudiantes from "./paginas/Estudiantes.jsx";
import DetalleEstudiante from "./paginas/DetalleEstudiante.jsx";
import Cargando from "./componentes/Cargando.jsx";
import LimiteErrores from "./componentes/LimiteErrores.jsx";

/**
 * Componente raíz. Decide qué pantalla mostrar según el estado:
 * sin sesión → Login; con sesión → lista de estudiantes o detalle de uno.
 */
export default function App() {
  const [docente, setDocente] = useState(null);
  const [revisando, setRevisando] = useState(Boolean(sesion.token()));
  const [idSeleccionado, setIdSeleccionado] = useState(null);

  // Al abrir la app, si ya hay un token guardado se valida con /api/auth/yo
  useEffect(() => {
    if (!sesion.token()) return;
    api.yo()
      .then(setDocente)
      .catch(() => sesion.borrar())
      .finally(() => setRevisando(false));
  }, []);

  const cerrarSesion = async () => {
    try {
      await api.salir();
    } finally {
      sesion.borrar();
      setDocente(null);
      setIdSeleccionado(null);
    }
  };

  if (revisando) return <Cargando texto="Revisando tu sesión…" />;
  if (!docente) return <Login alEntrar={setDocente} />;

  return (
    <>
      <BarraNavegacion nombre={docente.nombre} alSalir={cerrarSesion} alInicio={() => setIdSeleccionado(null)} />
      <main className="contenido">
        <LimiteErrores>
          {idSeleccionado ? (
            <DetalleEstudiante id={idSeleccionado} alVolver={() => setIdSeleccionado(null)} />
          ) : (
            <Estudiantes alVerDetalle={setIdSeleccionado} />
          )}
        </LimiteErrores>
      </main>
    </>
  );
}
