import { getApiBaseUrl } from '@utils/index'

/**
 * 基础请求函数
 * @param url 请求路径
 * @param options 请求选项
 * @returns Promise
 */
export const request = async <T>(url: string, options?: RequestInit): Promise<T> => {
  const baseUrl = getApiBaseUrl()
  const fullUrl = `${baseUrl}${url.startsWith('/') ? url : `/${url}`}`
  
  const response = await fetch(fullUrl, {
    headers: {
      'Content-Type': 'application/json'
    },
    ...options
  })
  
  if (!response.ok) {
    throw new Error(`请求失败: ${response.status} ${response.statusText}`)
  }
  
  return response.json() as Promise<T>
}

/**
 * GET请求
 * @param url 请求路径
 * @returns Promise
 */
export const get = <T>(url: string): Promise<T> => {
  return request<T>(url, { method: 'GET' })
}

/**
 * POST请求
 * @param url 请求路径
 * @param data 请求数据
 * @returns Promise
 */
export const post = <T>(url: string, data: any): Promise<T> => {
  return request<T>(url, {
    method: 'POST',
    body: JSON.stringify(data)
  })
}

/**
 * 获取代理URL
 * @returns 代理URL
 */
export const getProxyUrl = (): string => {
  return import.meta.env.VITE_API_PROXY_URL
} 