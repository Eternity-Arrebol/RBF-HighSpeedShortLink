import { fileURLToPath, URL } from 'node:url'
import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'

import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'

// https://vitejs.dev/config/
export default defineConfig(({ mode }) => {
    const env = loadEnv(mode, process.cwd(), '')
    const apiPath = env.VITE_API_PATH || ''
    const proxyTarget = (env.VITE_API_PROXY_TARGET || env.VITE_API_BASE_URL || '').replace(/\/$/, '')
    const proxy = apiPath && proxyTarget ? { [apiPath]: { target: proxyTarget, changeOrigin: true } } : undefined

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
        server: proxy ? { proxy } : undefined,
        preview: proxy ? { proxy } : undefined
    }
})
