/**
 * Aviso de éxito o error. No muestra nada si no hay texto.
 * @param {{ tipo: "exito" | "error", texto?: string, alCerrar?: () => void }} props
 */
export default function Mensaje({ tipo, texto, alCerrar }) {
  if (!texto) return null;
  return (
    <div className={`aviso ${tipo}`} role={tipo === "error" ? "alert" : "status"}>
      <span>{texto}</span>
      {alCerrar && (
        <button type="button" className="cerrar" aria-label="Cerrar aviso" onClick={alCerrar}>×</button>
      )}
    </div>
  );
}
