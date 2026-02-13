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
        // 在发送请求之前做些什么
        // console.log('url请求地址:', config.url);
        // config.headers['Content-Type'] = 'application/json;charset=UTF-8';
        const token = localStorage.getItem(tokenStorageKey)

        // 携带token并屏蔽一些地址(请求ip的地址)
        /* if (token && !config.url.includes('https://api64.ipify.org/?format=json')) {
            config.headers['token'] = token
        } */
        if (token) config.headers['Authorization'] = token

        // let user = localStorage.getItem('user') ? JSON.parse(localStorage.getItem('user')) : null;
        // config.headers['token'] =user?.token

        return config
    },
    (error) => {
        // 对请求错误做些什么
        return Promise.reject(error)
    }
)

// 添加响应拦截器
request.interceptors.response.use(
    (response) => {
        // 2xx 范围内的状态码都会触发该函数。
        // 对响应数据做点什么

        const responseData = response.data
        // console.log('res::' + response.data.code);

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
