import React from "react";
import { createRoot } from "react-dom/client";
import App from "./App.jsx";
import "./estilos.css";

// Punto de entrada: monta el componente raíz <App /> en el div#raiz de index.html.
createRoot(document.getElementById("raiz")).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>
);
