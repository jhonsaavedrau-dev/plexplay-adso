import { useEffect, useState } from "react";

const VACIO = { nombreCompleto: "", correo: "", fechaNacimiento: "", idGrupo: "" };

/**
 * Fecha de hoy en la zona horaria del equipo, como "AAAA-MM-DD".
 * (new Date("AAAA-MM-DD") se interpreta en UTC; en Colombia, UTC-5, eso dejaba pasar
 * la fecha de hoy como si fuera pasada. Defecto DEF-001 de las pruebas de GA9.)
 */
function hoyLocal() {
  const h = new Date();
  return `${h.getFullYear()}-${String(h.getMonth() + 1).padStart(2, "0")}-${String(h.getDate()).padStart(2, "0")}`;
}

/** Reglas de validación del lado del cliente (las mismas que valida la API). */
export function validar(d) {
  const errores = {};
  if (!/^[\p{L}][\p{L} '-]*\s[\p{L} '-]+$/u.test(d.nombreCompleto.trim())) {
    errores.nombreCompleto = "Escribe nombre y apellido, solo con letras.";
  } else if (d.nombreCompleto.trim().length > 80) {
    errores.nombreCompleto = "Máximo 80 caracteres.";
  }
  if (!/^[^\s@]+@[^\s@]+\.[a-z]{2,}$/i.test(d.correo.trim())) errores.correo = "Escribe un correo válido.";
  if (!d.fechaNacimiento) errores.fechaNacimiento = "Elige la fecha de nacimiento.";
  else if (d.fechaNacimiento >= hoyLocal()) errores.fechaNacimiento = "La fecha debe estar en el pasado.";
  if (!d.idGrupo) errores.idGrupo = "Elige un grupo.";
  return errores;
}

/**
 * Formulario controlado para crear o editar un estudiante.
 * Valida al enviar y muestra también los errores por campo que devuelva la API.
 * @param {{ grupos: object[], inicial?: object, erroresApi?: object, ocupado: boolean,
 *           alGuardar: (datos: object) => void, alCancelar: () => void }} props
 */
export default function FormularioEstudiante({ grupos, inicial, erroresApi = {}, ocupado, alGuardar, alCancelar }) {
  const [datos, setDatos] = useState(VACIO);
  const [errores, setErrores] = useState({});

  // Cuando cambia el estudiante a editar, se cargan sus datos en el formulario
  useEffect(() => {
    setDatos(inicial
      ? { nombreCompleto: inicial.nombreCompleto, correo: inicial.correo,
          fechaNacimiento: inicial.fechaNacimiento, idGrupo: String(inicial.grupo.id) }
      : VACIO);
    setErrores({});
  }, [inicial]);

  useEffect(() => setErrores(erroresApi), [erroresApi]);

  // Evento onChange: actualiza el campo que cambió
  const cambiar = (evento) => setDatos({ ...datos, [evento.target.name]: evento.target.value });

  // Evento onSubmit: valida y, si todo está bien, entrega los datos al padre
  const enviar = (evento) => {
    evento.preventDefault();
    const encontrados = validar(datos);
    setErrores(encontrados);
    if (Object.keys(encontrados).length === 0) {
      alGuardar({ ...datos, nombreCompleto: datos.nombreCompleto.trim(), correo: datos.correo.trim(), idGrupo: Number(datos.idGrupo) });
    }
  };

  const campo = (nombre, etiqueta, props = {}) => (
    <div className="campo">
      <label htmlFor={nombre}>{etiqueta}</label>
      <input id={nombre} name={nombre} value={datos[nombre]} onChange={cambiar}
             aria-invalid={Boolean(errores[nombre])} className={errores[nombre] ? "invalido" : ""} {...props} />
      {errores[nombre] && <small className="error-campo">{errores[nombre]}</small>}
    </div>
  );

  return (
    <form className="tarjeta formulario" onSubmit={enviar} noValidate>
      <h2>{inicial ? "Editar estudiante" : "Registrar estudiante"}</h2>
      {campo("nombreCompleto", "Nombre completo", { maxLength: 80, autoComplete: "off" })}
      {campo("correo", "Correo", { type: "email", maxLength: 100 })}
      <div className="dos">
        {campo("fechaNacimiento", "Fecha de nacimiento", { type: "date" })}
        <div className="campo">
          <label htmlFor="idGrupo">Grupo</label>
          <select id="idGrupo" name="idGrupo" value={datos.idGrupo} onChange={cambiar}
                  className={errores.idGrupo ? "invalido" : ""}>
            <option value="">Elige un grupo</option>
            {grupos.map((g) => <option key={g.id} value={g.id}>{g.nombre}</option>)}
          </select>
          {errores.idGrupo && <small className="error-campo">{errores.idGrupo}</small>}
        </div>
      </div>
      <div className="fila">
        <button type="submit" className="boton" disabled={ocupado}>{ocupado ? "Guardando…" : "Guardar"}</button>
        <button type="button" className="boton secundario" onClick={alCancelar}>Cancelar</button>
      </div>
    </form>
  );
}
