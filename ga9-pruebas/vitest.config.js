import { defineConfig } from "vitest/config";

export default defineConfig({
  esbuild: { jsx: "automatic" },
  test: {
    include: ["unitarias/**/*.test.js"],
    reporters: ["verbose", ["json", { outputFile: "resultados/unitarias.json" }]],
  },
  server: { fs: { allow: [".."] } },
});
