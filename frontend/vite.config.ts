import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

const api = { '/api': 'http://localhost:8080' }

export default defineConfig({
  plugins: [react()],
  server: { proxy: api, fs: { allow: ['..'] } },
  preview: { proxy: api },
})
