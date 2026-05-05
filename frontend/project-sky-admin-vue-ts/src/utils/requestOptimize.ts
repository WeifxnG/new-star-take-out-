import md5 from 'md5'

type PendingHandler = (message?: string) => void

type RequestConfigLike = {
  url?: string
  method?: string
  params?: any
  data?: any
}

const normalizeValue = (value: any) => {
  if (typeof value === 'undefined') {
    return ''
  }
  return typeof value === 'string' ? value : JSON.stringify(value)
}

// 根据请求地址、方法、参数计算唯一 key
const getRequestKey = (config?: RequestConfigLike) => {
  if (!config) {
    return md5(String(+new Date()))
  }

  return md5(
    [
      config.url || '',
      config.method || '',
      normalizeValue(config.params),
      normalizeValue(config.data),
    ].join('&')
  )
}

// 存储请求取消函数
const pending: Record<string, PendingHandler | undefined> = {}

const addPending = (key: string, cancel: PendingHandler) => {
  pending[key] = cancel
}

const checkPending = (key: string) => !!pending[key]

const removePending = (key?: string, cancelMessage?: string) => {
  if (!key || !pending[key]) {
    return
  }

  const cancel = pending[key]
  delete pending[key]

  if (cancelMessage && cancel) {
    cancel(cancelMessage)
  }
}

export { addPending, checkPending, getRequestKey, pending, removePending }
