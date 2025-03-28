import type {
  AxiosError,
  AxiosInstance,
  AxiosRequestConfig,
  AxiosResponse,
  InternalAxiosRequestConfig
} from 'axios'
import axios from 'axios'

import router from '@/router'
import { Modal, Notification } from '@arco-design/web-vue'
import { ACCESS_TOKEN_KEY, getToken } from './accessUtil'

/**
 * @description: request method
 */
export enum RequestEnum {
  GET = 'GET',
  POST = 'POST',
  PUT = 'PUT',
  DELETE = 'DELETE',
}

/**
 * @description:  contentType
 */
export enum ContentTypeEnum {
  // json
  JSON = 'application/json;charset=UTF-8',
  // form-data qs
  FORM_URLENCODED = 'application/x-www-form-urlencoded;charset=UTF-8',
  // form-data  upload
  FORM_DATA = 'multipart/form-data;charset=UTF-8',
}


export interface ResponseBody<T = any> {
  code: number
  data?: T
  message: string
}

export interface RequestConfigExtra {
  token?: boolean
  customDev?: boolean
  loading?: boolean
}

const instance: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? '/',
  timeout: 60000,
  headers: { 'Content-Type': ContentTypeEnum.JSON }
})
// const axiosLoading = new AxiosLoading()

async function requestHandler(
  config: InternalAxiosRequestConfig & RequestConfigExtra
): Promise<InternalAxiosRequestConfig> {
  // 处理请求前的url
  if (
    import.meta.env.DEV &&
    import.meta.env.VITE_APP_BASE_API_DEV &&
    import.meta.env.VITE_APP_BASE_URL_DEV &&
    config.customDev
  ) {
    //  替换url的请求前缀baseUrl
    config.baseURL = import.meta.env.VITE_APP_BASE_API_DEV
  }
  // const token = useAuthorization()
  const token = getToken()
  if (token && config.token !== false) config.headers.set(ACCESS_TOKEN_KEY, token)

  // if (config.loading) axiosLoading.addLoading()
  return config
}

function responseHandler(
  response: any
): ResponseBody<any> | AxiosResponse<any> | Promise<any> | any {
  const { code, message } = response.data
  if (code === 40100 || code === 40101) {

    // const token = useAuthorization()

    // 获取当前页面的路径部分，不包含域名和端口
    const currentPath = window.location.pathname + window.location.search + window.location.hash
    console.log('----', currentPath)

    // 检查当前是否已经在登录页，避免重复重定向
    if (currentPath.startsWith('/login')) {
      return
    }

    // 弹出 arco Design 的 Modal 提示框
    // Modal.info({
    //   title: '未登录',
    //   content: '您尚未登录，是否跳转到登录页？',
    //   cancelText: '取消',
    //   okText: '确认',
    //   onOk: () => {
    //     router.replace(`/login?redirect=${encodeURIComponent(currentPath)}`)
    //   }
    // });

    // 抛出错误以中断后续逻辑
    return
  }

  if (code !== 0) {
    throw new Error(message ?? '服务异常')
  }
  return response.data
}

function errorHandler(error: AxiosError): Promise<any> {
  // const token = useAuthorization()
  // const notification = useNotification()

  if (error.response) {
    const { data, status, statusText } = error.response as AxiosResponse<ResponseBody>
    if (status === 401) {
      Notification.error({
        title: '401',
        content: data?.message || statusText,
        duration: 3
      })
      /**
       * 这里处理清空用户信息和token的逻辑，后续扩展
       */
      // token.value = null

      // 获取当前页面的路径，不包含域名和端口
      const currentPath = window.location.pathname + window.location.search + window.location.hash

      // 检查当前是否已经在登录页，避免重复重定向
      if (currentPath.startsWith('/login')) {
        return Promise.reject(error)
      }

      router
        .push({
          path: '/login',
          query: {
            redirect: currentPath
          }
        })
        .then(() => {})
    } else if (status === 403) {
      Notification.error({
        title: '403',
        content: data?.message || statusText,
        duration: 3
      })
    } else if (status === 500) {
      Notification.error({
        title: '500',
        content: data?.message || statusText,
        duration: 3
      })
    } else {
      Notification.error({
        title: '服务错误',
        content: data?.message || statusText,
        duration: 3
      })
    }
  }
  return Promise.reject(error)
}

interface AxiosOptions<T> {
  url: string
  params?: T
  data?: T
}

instance.interceptors.request.use(requestHandler)

instance.interceptors.response.use(responseHandler, errorHandler)

export default instance

function instancePromise<R = any, T = any>(
  options: AxiosOptions<T> & RequestConfigExtra
): Promise<ResponseBody<R>> {
  // const { loading } = options
  return new Promise((resolve, reject) => {
    instance
      .request(options)
      .then(res => {
        resolve(res as any)
      })
      .catch((e: Error | AxiosError) => {
        reject(e)
      })
      .finally(() => {
        // if (loading) axiosLoading.closeLoading()
      })
  })
}

export function useGet<R = any, T = any>(
  url: string,
  params?: T,
  config?: AxiosRequestConfig & RequestConfigExtra
): Promise<ResponseBody<R>> {
  const options = {
    url,
    params,
    method: RequestEnum.GET,
    ...config
  }
  return instancePromise<R, T>(options)
}

export function usePost<R = any, T = any>(
  url: string,
  data?: T,
  config?: AxiosRequestConfig & RequestConfigExtra
): Promise<ResponseBody<R>> {
  const options = {
    url,
    data,
    method: RequestEnum.POST,
    ...config
  }
  return instancePromise<R, T>(options)
}

export function usePut<R = any, T = any>(
  url: string,
  data?: T,
  config?: AxiosRequestConfig & RequestConfigExtra
): Promise<ResponseBody<R>> {
  const options = {
    url,
    data,
    method: RequestEnum.PUT,
    ...config
  }
  return instancePromise<R, T>(options)
}

export function useDelete<R = any, T = any>(
  url: string,
  data?: T,
  config?: AxiosRequestConfig & RequestConfigExtra
): Promise<ResponseBody<R>> {
  const options = {
    url,
    data,
    method: RequestEnum.DELETE,
    ...config
  }
  return instancePromise<R, T>(options)
}
