import { defineConfig } from "vitest/config";

export default defineConfig({
  esbuild: { jsx: "automatic" },
  test: {
    include: ["unitarias/**/*.test.js"],
    reporters: ["verbose", ["json", { outputFile: "resultados/unitarias.json" }]],
    // GA11: cobertura del código del front-end que tocan las pruebas unitarias
    coverage: {
      provider: "v8",
      allowExternal: true,
      include: ["**/frontend/src/componentes/FormularioEstudiante.jsx"],
      reporter: ["text", "json-summary"],
      reportsDirectory: "resultados/ga11/cobertura",
    },
  },
  server: { fs: { allow: [".."] } },
});
