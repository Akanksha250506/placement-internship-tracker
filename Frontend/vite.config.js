import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

const viteEnvRedirect = () => ({
  name: 'vite-env-redirect',
  configureServer(server) {
    server.middlewares.use('/node_modules/vite/dist/client/env.mjs', (_request, response) => {
      response.writeHead(302, { Location: '/@vite/env' })
      response.end()
    })
  },
})

// https://vite.dev/config/
export default defineConfig({
  plugins: [viteEnvRedirect(), react()],
  cacheDir: 'node_modules/.vite-clean',
  optimizeDeps: {
    force: true,
  },
})
