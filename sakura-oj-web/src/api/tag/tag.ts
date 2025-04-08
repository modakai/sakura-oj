import { useGet } from '@/utils/request'

/**
 * 获取所有标签
 * @returns 
 */
export function getTagAllApi() {
  return useGet<API.Tag[]>('/tag/all')
}