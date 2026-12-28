import react from '@vitejs/plugin-react';
import { defineConfig } from 'vite';

// Geliştirirken arayüz 5173'te, backend 8080'de çalışır. İstekler buradan iletildiği için
// tarayıcı tek adres görür, backend'e CORS ayarı gerekmez.
const backend = 'http://127.0.0.1:8080';

export default defineConfig({
  plugins: [react()],
  server: {
    // Yazılmazsa Windows'ta yalnız IPv6 dinlenir, Java ile yazılan E2E testleri bağlanamaz.
    host: '127.0.0.1',
    port: 5173,
    strictPort: true,
    proxy: {
      '/api': backend,
      '/ws': { target: backend, ws: true },
    },
  },
});
