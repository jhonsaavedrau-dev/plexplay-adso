/** Indicador de carga accesible (role="status" lo anuncia el lector de pantalla). */
export default function Cargando({ texto = "Cargando…" }) {
  return (
    <p className="cargando" role="status">
      <span className="giro" aria-hidden="true" /> {texto}
    </p>
  );
}
