// Pruebas unitarias (Vitest) de las reglas de validación del formulario de estudiantes.
import { describe, it, expect } from "vitest";
import { validar } from "../../ga8-aa1-sistema-integrado/frontend/src/componentes/FormularioEstudiante.jsx";

const valido = { nombreCompleto: "Laura Méndez Ruiz", correo: "laura@ejemplo.co", fechaNacimiento: "2004-03-12", idGrupo: "1" };

describe("validar(): formulario de estudiante", () => {
  it("UT-01 acepta un estudiante con todos los datos correctos", () => {
    expect(validar(valido)).toEqual({});
  });
  it("UT-02 exige nombre y apellido", () => {
    expect(validar({ ...valido, nombreCompleto: "Laura" }).nombreCompleto).toBeDefined();
  });
  it("UT-03 acepta tildes, eñes, apóstrofos y guiones en el nombre", () => {
    expect(validar({ ...valido, nombreCompleto: "Iñaki O'Neil Pérez-Gómez" })).toEqual({});
  });
  it("UT-04 rechaza números y caracteres especiales en el nombre", () => {
    expect(validar({ ...valido, nombreCompleto: "Pedro 3000" }).nombreCompleto).toBeDefined();
    expect(validar({ ...valido, nombreCompleto: "Ana <script>" }).nombreCompleto).toBeDefined();
  });
  it("UT-05 limita el nombre a 80 caracteres", () => {
    const largo = "Ana " + "b".repeat(80);
    expect(validar({ ...valido, nombreCompleto: largo }).nombreCompleto).toBe("Máximo 80 caracteres.");
  });
  it("UT-06 rechaza correos mal escritos", () => {
    for (const correo of ["laura", "laura@", "laura@ejemplo", "la ura@ejemplo.co", "laura@ejemplo.c"]) {
      expect(validar({ ...valido, correo }).correo, correo).toBe("Escribe un correo válido.");
    }
  });
  it("UT-07 exige la fecha y que esté en el pasado", () => {
    expect(validar({ ...valido, fechaNacimiento: "" }).fechaNacimiento).toBe("Elige la fecha de nacimiento.");
    expect(validar({ ...valido, fechaNacimiento: "2031-01-01" }).fechaNacimiento).toBe("La fecha debe estar en el pasado.");
  });
  it("UT-08 exige elegir un grupo", () => {
    expect(validar({ ...valido, idGrupo: "" }).idGrupo).toBe("Elige un grupo.");
  });
  it("UT-09 reporta todos los errores a la vez", () => {
    const vacio = { nombreCompleto: "", correo: "", fechaNacimiento: "", idGrupo: "" };
    expect(Object.keys(validar(vacio)).sort()).toEqual(["correo", "fechaNacimiento", "idGrupo", "nombreCompleto"]);
  });
  it("UT-10 rechaza la fecha de hoy como fecha de nacimiento", () => {
    const hoy = new Date();
    const local = `${hoy.getFullYear()}-${String(hoy.getMonth() + 1).padStart(2, "0")}-${String(hoy.getDate()).padStart(2, "0")}`;
    expect(validar({ ...valido, fechaNacimiento: local }).fechaNacimiento).toBe("La fecha debe estar en el pasado.");
  });
});
