import axios from 'axios'

const baseURL = import.meta.env.VITE_API_BASE_URL
const timeout = Number(5000)
const tokenStorageKey = import.meta.env.VITE_TOKEN_STORAGE_KEY

// 创建axios对象
const request = axios.create({
    baseURL,
    timeout
})

// 添加请求拦截器
// 可以用于添加请求头，比如token
request.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem(tokenStorageKey)
        if (token) config.headers['Authorization'] = token
        return config
    },
    (error) => {
        return Promise.reject(error)
    }
)

// 添加响应拦截器
request.interceptors.response.use(
    (response) => {
        const responseData = response.data
        if (responseData && typeof responseData === 'object' && 'code' in responseData) {
            if (responseData.code !== '0_00_000') {
                return Promise.reject(responseData)
            }
            return responseData.data
        }

        return responseData
    },
    (error) => {
        // 超出 2xx 范围的状态码都会触发该函数。
        // 对响应错误做点什么
        return Promise.reject(error)
    }
)

export default request
