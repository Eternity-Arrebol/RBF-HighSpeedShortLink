import axios from 'axios'
import { ElLoading, ElMessage } from 'element-plus'

let loadingInstance
let loadingCount = 0

function startLoading() {
    if (loadingCount === 0) {
        loadingInstance = ElLoading.service({ text: '加载中...', lock: true })
    }
    loadingCount += 1
}

function endLoading() {
    if (loadingCount <= 0) return
    loadingCount -= 1
    if (loadingCount === 0 && loadingInstance) {
        loadingInstance.close()
        loadingInstance = undefined
    }
}

// 创建axios对象
const request = axios.create({
    baseURL: import.meta.env.VITE_BASE_API,
    timeout: 5000, // 超时时间
})

// 添加请求拦截器
// 可以用于添加请求头，比如token
request.interceptors.request.use((config) => {
    startLoading()
    // 在发送请求之前做些什么
    // console.log('url请求地址:', config.url);
    // config.headers['Content-Type'] = 'application/json;charset=UTF-8';
    const token = localStorage.getItem('token')

    // 携带token并屏蔽一些地址(请求ip的地址)
    /* if (token && !config.url.includes('https://api64.ipify.org/?format=json')) {
        config.headers['token'] = token
    } */
    if (token) config.headers['Authorization'] = token

    // let user = localStorage.getItem('user') ? JSON.parse(localStorage.getItem('user')) : null;
    // config.headers['token'] =user?.token

    return config
}, (error) => {
    endLoading()
    // 对请求错误做些什么
    return Promise.reject(error)
});

// 添加响应拦截器
request.interceptors.response.use((response) => {
    // 2xx 范围内的状态码都会触发该函数。
    // 对响应数据做点什么
    endLoading()

    const responseData = response.data

    if (responseData && typeof responseData === 'object' && 'code' in responseData) {
        if (responseData.code !== '0_00_000') {
            ElMessage.error(responseData.msg || '请求失败')
            return Promise.reject(responseData)
        }
        return responseData.data
    }

    return responseData
}, (error) => {
    // 超出 2xx 范围的状态码都会触发该函数。
    // 对响应错误做点什么
    // endLoading()
    if (error.response && error.response.data) {
        const msg = error.response.data.msg || '请求失败'
        const code = error.response.data.code ? `（${error.response.data.code}）` : ''
        ElMessage.error(`${msg}${code}`)
    } else {
        ElMessage.error('网络异常，请稍后重试')
    }
    return Promise.reject(error)
});

export default request
