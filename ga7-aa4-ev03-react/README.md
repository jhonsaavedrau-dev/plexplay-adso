# GA7-220501096-AA4-EV03 · Componente front-end del proyecto (React)

Front-end del **panel docente de PLEX PLAY** hecho con **React 18 y Vite**. El docente inicia
sesión, consulta y filtra a sus estudiantes, los registra, edita y elimina, y revisa el progreso
de cada uno. Los datos vienen de la API del proyecto (GA7-AA5-EV03).

## Componentes

| Componente | Tipo | Responsabilidad |
|---|---|---|
| `App` | función | Decide la pantalla según la sesión (login, lista o detalle) |
| `Login` | función (página) | Formulario de ingreso; guarda el token |
| `Estudiantes` | función (página) | Lista, filtro por grupo, búsqueda, registrar, editar, eliminar |
| `DetalleEstudiante` | función (página) | Tarjetas de progreso, barra de avance e historial de intentos |
| `BarraNavegacion` | función | Marca, docente y botón Salir |
| `TablaEstudiantes` | función | Tabla presentacional; avisa acciones con callbacks |
| `FormularioEstudiante` | función | Formulario controlado con validación |
| `TarjetaDato`, `BarraProgreso`, `Mensaje`, `Cargando` | función | Piezas visuales reutilizables |
| `LimiteErrores` | **clase** | Atrapa errores de los hijos (error boundary) |

Hooks usados: `useState`, `useEffect`, `useMemo`, `useCallback`.
Eventos usados: `onClick`, `onChange`, `onSubmit`.

## Cómo ejecutarlo

1. Encender la API: en `ga7-aa5-ev03-api-proyecto`, `mvn spring-boot:run` (puerto 8084).
2. En esta carpeta: `npm install` y `npm run dev`.
3. Abrir http://localhost:5173 e ingresar con `docente.demo` / `Docente2026`.

Para otra URL de la API se define `VITE_API_URL`. `npm run build` genera la versión de producción en `dist/`.

Jhon Alexander Saavedra Badillo · Ficha 3186664
