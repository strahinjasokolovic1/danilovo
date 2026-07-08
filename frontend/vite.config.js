import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// port 5173 je fiksiran jer backend CORS dozvoljava samo taj origin
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    strictPort: true,
  },
});
