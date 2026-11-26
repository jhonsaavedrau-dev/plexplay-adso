/**
 * Barra de progreso con porcentaje. Usa el elemento nativo <progress>.
 * @param {{ valor: number, maximo: number, etiqueta: string }} props
 */
export default function BarraProgreso({ valor, maximo, etiqueta }) {
  const porcentaje = maximo > 0 ? Math.min(100, Math.round((valor / maximo) * 100)) : 0;
  return (
    <div className="progreso">
      <div className="fila">
        <span>{etiqueta}</span>
        <strong>{porcentaje} %</strong>
      </div>
      <progress value={porcentaje} max="100" aria-label={etiqueta}>{porcentaje} %</progress>
    </div>
  );
}
