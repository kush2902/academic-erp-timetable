import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// The port must match the Google "JavaScript origin" and the back end's CORS setting
export default defineConfig({
  plugins: [react()],
  server: { port: 5173, strictPort: true },
});
