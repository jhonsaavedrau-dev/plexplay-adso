/** Tarjeta con un dato numérico destacado (intentos, XP, promedio…). */
export default function TarjetaDato({ titulo, valor, detalle }) {
  return (
    <div className="tarjeta dato">
      <span>{titulo}</span>
      <strong>{valor}</strong>
      {detalle && <small>{detalle}</small>}
    </div>
  );
}
