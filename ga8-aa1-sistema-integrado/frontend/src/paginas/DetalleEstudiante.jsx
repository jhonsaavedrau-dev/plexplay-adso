import { useEffect, useState } from "react";
import { api } from "../servicios/api.js";
import Cargando from "../componentes/Cargando.jsx";
import Mensaje from "../componentes/Mensaje.jsx";
import TarjetaDato from "../componentes/TarjetaDato.jsx";
import BarraProgreso from "../componentes/BarraProgreso.jsx";

const META_LECCIONES = 5; // lecciones de la unidad que se muestran como meta en la barra

/** Progreso e historial de intentos de un estudiante. */
export default function DetalleEstudiante({ id, alVolver }) {
  const [progreso, setProgreso] = useState(null);
  const [intentos, setIntentos] = useState([]);
  const [error, setError] = useState("");

  useEffect(() => {
    let activo = true; // evita actualizar el estado si el componente ya se desmontó
    Promise.all([api.progreso(id), api.intentos(id)])
      .then(([p, i]) => { if (activo) { setProgreso(p); setIntentos(i); } })
      .catch((e) => activo && setError(e.message));
    return () => { activo = false; };
  }, [id]);

  if (error) return <Mensaje tipo="error" texto={error} />;
  if (!progreso) return <Cargando texto="Cargando el progreso…" />;

  return (
    <section>
      <button type="button" className="enlace" onClick={alVolver}>‹ Volver a la lista</button>
      <h1>{progreso.nombre}</h1>
      <p className="nota">{progreso.grupo}</p>
      <div className="datos">
        <TarjetaDato titulo="Intentos" valor={progreso.intentos} />
        <TarjetaDato titulo="Lecciones aprobadas" valor={progreso.leccionesAprobadas} detalle="con 70 o más" />
        <TarjetaDato titulo="XP ganado" valor={progreso.xpGanado} />
        <TarjetaDato titulo="Promedio" valor={progreso.intentos ? progreso.promedio : "-"} />
      </div>
      <BarraProgreso valor={progreso.leccionesAprobadas} maximo={META_LECCIONES} etiqueta={`Avance de la unidad (${META_LECCIONES} lecciones)`} />
      <h2>Historial de intentos</h2>
      {intentos.length === 0 ? <p className="vacio">Todavía no tiene intentos.</p> : (
        <div className="tabla-scroll">
          <table>
            <thead><tr><th>Fecha</th><th>Lección</th><th>Puntaje</th><th>Tiempo</th><th>Resultado</th></tr></thead>
            <tbody>
              {intentos.map((i) => (
                <tr key={i.id}>
                  <td>{i.fecha}</td>
                  <td>{i.leccion.codigo} · {i.leccion.titulo}</td>
                  <td>{i.puntaje}</td>
                  <td>{Math.floor(i.segundos / 60)} min {i.segundos % 60} s</td>
                  <td><span className={`estado ${i.aprobado ? "bien" : "mal"}`}>{i.aprobado ? "Aprobada" : "No aprobada"}</span></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
