import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    host: '0.0.0.0',
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '/auth': {
        target: 'http://localhost:9000',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/auth/, ''),
        configure: (proxy) => {
          proxy.on('proxyRes', (proxyRes) => {
            const loc = proxyRes.headers['location'];
            if (loc && typeof loc === 'string' && loc.startsWith('http://localhost:9000/')) {
              proxyRes.headers['location'] =
                loc.replace('http://localhost:9000', 'http://localhost:5173/auth');
            }
          });
        },
      },
    },
  },
})
