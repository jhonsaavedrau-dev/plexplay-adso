import { Component } from "react";

/**
 * Componente de CLASE: atrapa los errores de sus hijos y muestra un aviso en
 * lugar de dejar la pantalla en blanco. Los límites de error solo se pueden
 * escribir como clase porque usan getDerivedStateFromError y componentDidCatch.
 */
export default class LimiteErrores extends Component {
  constructor(props) {
    super(props);
    this.state = { hayError: false };
  }

  static getDerivedStateFromError() {
    return { hayError: true };
  }

  componentDidCatch(error, info) {
    // En producción aquí se enviaría el error a un servicio de monitoreo
    console.error("Error en la interfaz:", error, info.componentStack);
  }

  render() {
    if (this.state.hayError) {
      return (
        <div className="aviso error" role="alert">
          Algo falló al mostrar esta sección.{" "}
          <button type="button" className="enlace" onClick={() => this.setState({ hayError: false })}>
            Intentar de nuevo
          </button>
        </div>
      );
    }
    return this.props.children;
  }
}
