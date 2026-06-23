import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'

export default defineConfig({
  plugins: [
    vue(),
    AutoImport({
      resolvers: [ElementPlusResolver()],
      imports: ['vue', 'vue-router', 'pinia'],
      dts: 'types/auto-imports.d.ts',
    }),
    Components({
      resolvers: [ElementPlusResolver()],
      dts: 'types/components.d.ts',
    }),
  ],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src'),
    },
  },
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        configure(proxy) {
          // ============================================================
          // SSE 流式端点：禁用代理缓冲，确保实时推流到浏览器
          // Spring SseEmitter → http-proxy → browser EventSource/fetch
          // ============================================================

          // 1. 请求阶段：确保后端知道这是 SSE 请求
          proxy.on('proxyReq', (proxyReq, req) => {
            if (req.url?.startsWith('/api/init/execute')) {
              proxyReq.setHeader('Accept', 'text/event-stream')
              proxyReq.setHeader('Cache-Control', 'no-cache')
            }
          })

          // 2. 响应阶段：移除缓冲头 + 立即 flush headers
          proxy.on('proxyRes', (proxyRes, req, res) => {
            if (req.url?.startsWith('/api/init/execute')) {
              // SSE ≠ 固定长度内容，移除 content-length 防止代理等待完整响应
              delete proxyRes.headers['content-length']
              // 禁止代理层/nginx/浏览器缓存
              proxyRes.headers['cache-control'] = 'no-cache, no-transform'
              proxyRes.headers['x-accel-buffering'] = 'no'
              proxyRes.headers['connection'] = 'keep-alive'
              // 立即发送响应头，浏览器开始接收 SSE 事件流
              res.flushHeaders()
            }
          })
        },
      },
    },
  },
})
