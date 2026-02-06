import { fileURLToPath, URL } from 'node:url'
import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'

import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'

// https://vitejs.dev/config/
export default defineConfig(({ mode }) => {
    const env = loadEnv(mode, process.cwd(), '')
    const proxyTarget = env.VITE_PROXY_TARGET

    return {
        plugins: [
            vue(),
            AutoImport({
                resolvers: [ElementPlusResolver()]
            }),
            Components({
                resolvers: [ElementPlusResolver()]
            })
        ],
        resolve: {
            alias: {
                '@': fileURLToPath(new URL('./src', import.meta.url))
            }
        },
        build: {
            rollupOptions: {
                output: {
                    manualChunks: {
                        vue: ['vue', 'vue-router', 'pinia'],
                        element: ['element-plus', '@element-plus/icons-vue'],
                        echarts: ['echarts'],
                        axios: ['axios']
                    }
                }
            }
        },
        server: proxyTarget
            ? {
                  proxy: {
                      '/api': {
                          target: proxyTarget,
                          changeOrigin: true
                      },
                      '/v1': {
                          target: proxyTarget,
                          changeOrigin: true
                      }
                  }
              }
            : undefined
    }
})
