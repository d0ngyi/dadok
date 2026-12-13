import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// /api 로 시작하는 요청은 Spring 서버(8080)로 대신 전달한다. (프록시)
// 브라우저 입장에서는 같은 주소(5173)로 보내는 거라 CORS 설정이 필요 없다.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
