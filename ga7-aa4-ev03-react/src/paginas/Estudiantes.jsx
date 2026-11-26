import { useCallback, useEffect, useMemo, useState } from "react";
import { api } from "../servicios/api.js";
import Cargando from "../componentes/Cargando.jsx";
import Mensaje from "../componentes/Mensaje.jsx";
import FormularioEstudiante from "../componentes/FormularioEstudiante.jsx";
import TablaEstudiantes from "../componentes/TablaEstudiantes.jsx";

/**
 * Pantalla principal: lista de estudiantes con filtro por grupo, búsqueda y
 * formulario para registrar o editar. Todo se guarda en la API.
 */
export default function Estudiantes({ alVerDetalle }) {
  const [grupos, setGrupos] = useState([]);
  const [estudiantes, setEstudiantes] = useState([]);
  const [idGrupo, setIdGrupo] = useState("");
  const [busqueda, setBusqueda] = useState("");
  const [cargando, setCargando] = useState(true);
  const [aviso, setAviso] = useState({ tipo: "", texto: "" });
  const [formulario, setFormulario] = useState(null); // null: cerrado · {}: nuevo · objeto: editar
  const [erroresApi, setErroresApi] = useState({});
  const [ocupado, setOcupado] = useState(false);

  // useCallback evita crear la función en cada render; se usa en useEffect
  const cargar = useCallback(async () => {
    setCargando(true);
    try {
      const [g, e] = await Promise.all([api.grupos(), api.estudiantes(idGrupo)]);
      setGrupos(g);
      setEstudiantes(e);
    } catch (error) {
      setAviso({ tipo: "error", texto: error.message });
    } finally {
      setCargando(false);
    }
  }, [idGrupo]);

  useEffect(() => { cargar(); }, [cargar]);

  // useMemo: la búsqueda se recalcula solo cuando cambian la lista o el texto
  const filtrados = useMemo(() => {
    const t = busqueda.trim().toLowerCase();
    return t ? estudiantes.filter((e) => e.nombreCompleto.toLowerCase().includes(t) || e.correo.includes(t)) : estudiantes;
  }, [estudiantes, busqueda]);

  const guardar = async (datos) => {
    setOcupado(true);
    setErroresApi({});
    try {
      const editando = formulario && formulario.id;
      const guardado = editando ? await api.actualizarEstudiante(formulario.id, datos) : await api.crearEstudiante(datos);
      setAviso({ tipo: "exito", texto: `${guardado.nombreCompleto} ${editando ? "actualizado(a)" : "registrado(a)"} correctamente.` });
      setFormulario(null);
      cargar();
    } catch (error) {
      setErroresApi(error.campos || {});
      setAviso({ tipo: "error", texto: error.message });
    } finally {
      setOcupado(false);
    }
  };

  const eliminar = async (estudiante) => {
    if (!window.confirm(`¿Eliminar a ${estudiante.nombreCompleto}?`)) return;
    try {
      await api.eliminarEstudiante(estudiante.id);
      setAviso({ tipo: "exito", texto: `${estudiante.nombreCompleto} eliminado(a).` });
      cargar();
    } catch (error) {
      setAviso({ tipo: "error", texto: error.message });
    }
  };

  return (
    <section>
      <div className="fila">
        <h1>Estudiantes</h1>
        {!formulario && <button type="button" className="boton" onClick={() => setFormulario({})}>+ Registrar estudiante</button>}
      </div>
      <Mensaje tipo={aviso.tipo} texto={aviso.texto} alCerrar={() => setAviso({ tipo: "", texto: "" })} />

      {formulario && (
        <FormularioEstudiante
          grupos={grupos}
          inicial={formulario.id ? formulario : null}
          erroresApi={erroresApi}
          ocupado={ocupado}
          alGuardar={guardar}
          alCancelar={() => { setFormulario(null); setErroresApi({}); }}
        />
      )}

      <div className="filtros">
        <label htmlFor="filtro-grupo">Grupo</label>
        <select id="filtro-grupo" value={idGrupo} onChange={(e) => setIdGrupo(e.target.value)}>
          <option value="">Todos</option>
          {grupos.map((g) => <option key={g.id} value={g.id}>{g.nombre}</option>)}
        </select>
        <label htmlFor="buscar">Buscar</label>
        <input id="buscar" type="search" placeholder="Nombre o correo" value={busqueda} onChange={(e) => setBusqueda(e.target.value)} />
        <span className="nota">{filtrados.length} estudiante(s)</span>
      </div>

      {cargando ? <Cargando /> : (
        <TablaEstudiantes estudiantes={filtrados} alVer={alVerDetalle}
                          alEditar={(e) => { setFormulario(e); window.scrollTo(0, 0); }} alEliminar={eliminar} />
      )}
    </section>
  );
}
