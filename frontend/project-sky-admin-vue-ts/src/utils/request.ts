import axios, { AxiosResponse } from 'axios'
import { UserModule } from '@/store/modules/user'
import { checkPending, getRequestKey, addPending, removePending } from './requestOptimize'
import router from '@/router'

const CancelToken = axios.CancelToken
export const DUPLICATE_REQUEST_MESSAGE = '重复请求'

const service = axios.create({
  baseURL: process.env.VUE_APP_BASE_API,
  timeout: 600000,
})

// 统一请求 key 的 URL，避免 baseURL 拼接前后不一致导致 pending 无法清理。
const normalizeUrlForKey = (config: any) => {
  const baseURL = (config && config.baseURL) || ''
  const url = (config && config.url) || ''

  if (!baseURL || /^https?:\/\//i.test(url) || url.startsWith(baseURL)) {
    return url
  }

  const normalizedBase = baseURL.endsWith('/') ? baseURL.slice(0, -1) : baseURL
  const normalizedUrl = url.startsWith('/') ? url : `/${url}`
  return `${normalizedBase}${normalizedUrl}`
}

const buildKey = (config: any) => {
  return getRequestKey({
    ...config,
    url: normalizeUrlForKey(config),
  })
}

// 请求拦截：注入 token、处理 GET 参数、去重并挂载 cancel token。
service.interceptors.request.use(
  (config: any) => {
    if (UserModule.token) {
      config.headers.token = UserModule.token
    }

    if (config.method === 'get' && config.params) {
      let url = `${config.url}?`
      for (const propName of Object.keys(config.params)) {
        const value = config.params[propName]
        const part = `${encodeURIComponent(propName)}=`
        if (value !== null && typeof value !== 'undefined') {
          if (typeof value === 'object') {
            for (const key of Object.keys(value)) {
              const params = `${propName}[${key}]`
              const subPart = `${encodeURIComponent(params)}=`
              url += `${subPart}${encodeURIComponent(value[key])}&`
            }
          } else {
            url += `${part}${encodeURIComponent(value)}&`
          }
        }
      }
      config.url = url.slice(0, -1)
      config.params = {}
    }

    const key = buildKey(config)
    const source = CancelToken.source()
    config.cancelToken = source.token

    if (checkPending(key)) {
      source.cancel(DUPLICATE_REQUEST_MESSAGE)
      return config
    }

    addPending(key, source.cancel)

    return config
  },
  (error: any) => Promise.reject(error)
)

// 响应拦截：清理 pending，保持返回 AxiosResponse 兼容旧业务代码。
service.interceptors.response.use(
  (response: AxiosResponse<any>) => {
    if (response.data && response.data.status === 401) {
      router.push('/login')
    }

    if (response.config && response.config.url) {
      const key = buildKey(response.config)
      removePending(key)
    }

    return response
  },
  (error: any) => {
    if (axios.isCancel(error)) {
      return new Promise(() => {})
    }

    if (error && error.response) {
      if (error.response.status === 401) {
        router.push('/login')
      }
    }

    if (error && error.config && error.config.url) {
      const key = buildKey(error.config)
      removePending(key)
    }

    return Promise.reject(error)
  }
)

export default service
