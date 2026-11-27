/**
 * Tabla de estudiantes. Recibe la lista por props y avisa al padre las
 * acciones (ver, editar, eliminar) con funciones callback.
 */
export default function TablaEstudiantes({ estudiantes, alVer, alEditar, alEliminar }) {
  if (estudiantes.length === 0) {
    return <p className="vacio">No hay estudiantes con ese filtro.</p>;
  }
  return (
    <div className="tabla-scroll">
      <table>
        <thead>
          <tr><th>Nombre</th><th>Correo</th><th>Grupo</th><th>Nacimiento</th><th>Acciones</th></tr>
        </thead>
        <tbody>
          {estudiantes.map((e) => (
            <tr key={e.id}>
              <td><button type="button" className="enlace" onClick={() => alVer(e.id)}>{e.nombreCompleto}</button></td>
              <td>{e.correo}</td>
              <td>{e.grupo.nombre}</td>
              <td>{e.fechaNacimiento}</td>
              <td className="acciones">
                <button type="button" className="enlace" onClick={() => alEditar(e)}>Editar</button>
                <button type="button" className="enlace peligro" onClick={() => alEliminar(e)}>Eliminar</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
