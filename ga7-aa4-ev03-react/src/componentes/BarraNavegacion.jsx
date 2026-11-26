/**
 * Barra superior con la marca, el nombre del docente y el botón para salir.
 * @param {{ nombre: string, alSalir: () => void, alInicio: () => void }} props
 */
export default function BarraNavegacion({ nombre, alSalir, alInicio }) {
  return (
    <header className="barra">
      <button type="button" className="marca" onClick={alInicio}>
        <span className="logo">P</span> PLEX PLAY <small>Panel docente</small>
      </button>
      <div className="barra-usuario">
        <span>Hola, {nombre}</span>
        <button type="button" className="enlace claro" onClick={alSalir}>Salir</button>
      </div>
    </header>
  );
}
