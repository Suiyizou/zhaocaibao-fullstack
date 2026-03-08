import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
  css: {
    preprocessorOptions: {
      scss: {
        // 可以在这里注入全局 SCSS 变量，如果需要的话
        // additionalData: `@use "@/assets/variables.scss" as *;`
      }
    }
  },
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080', // SpringBoot 后端地址
        changeOrigin: true,
        // 如果后端接口本身带 /api，则不需要 rewrite
      },
      '/uploads': {
        target: 'http://localhost:8080', // 图片/文件存储服务的地址
        changeOrigin: true,
      },
      '/ws-chat': {
        target: 'http://localhost:8080', // WebSocket 后端地址
        changeOrigin: true,
        ws: true, // 启用 WebSocket 代理
      },
    },
  },
})
