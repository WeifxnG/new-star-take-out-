export const ADMIN_REFRESH_EVENT = 'sky-admin-refresh'

type AdminRefreshDetail = {
  source?: string
  type?: number
  orderId?: string | number
}

type AdminRefreshHandler = (detail: AdminRefreshDetail) => void

export const dispatchAdminRefresh = (detail: AdminRefreshDetail = {}) => {
  window.dispatchEvent(new CustomEvent(ADMIN_REFRESH_EVENT, { detail }))
}

export const addAdminRefreshListener = (handler: AdminRefreshHandler) => {
  const listener = (event: Event) => {
    handler(((event as CustomEvent).detail || {}) as AdminRefreshDetail)
  }

  window.addEventListener(ADMIN_REFRESH_EVENT, listener as EventListener)

  return () => {
    window.removeEventListener(ADMIN_REFRESH_EVENT, listener as EventListener)
  }
}
