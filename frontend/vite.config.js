import react from '@vitejs/plugin-react';
import { defineConfig } from 'vite';
import tailwindcss from '@tailwindcss/vite';

// https://vite.dev/config/
export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    // SCRUM-31: the React dev server (port 5173) forwards every request that starts
    // with /api to Spring Boot (port 8080). The browser only ever talks to 5173,
    // so there are no CORS errors and the backend needs no CORS config.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
});
