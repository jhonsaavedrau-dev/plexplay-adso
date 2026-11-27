import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// El build se deja dentro del backend: Spring Boot lo sirve como contenido estático.
export default defineConfig({
  plugins: [react()],
  build: { outDir: "../backend/src/main/resources/static", emptyOutDir: true },
  server: { port: 5173, proxy: { "/api": "http://localhost:8084" } },
});
