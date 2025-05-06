import  { usePost } from '@/utils/request'

/**
 * 获取题解列表
 * @param params 分页参数
 * @returns 题解列表
 */
export const getSolutionListPageVoApi = (params: API.Problem.SolutionQueryRequest) => {
  return usePost<API.Problem.SolutionVoPage, API.Problem.SolutionQueryRequest>('/problem/solution/list/page/vo', params)
}

/**
 * 发布题解
 * @param params 题解信息
 * @returns 题解
 */
export const publishSolutionApi = (params: API.Problem.SolutionAddRequest) => {
  return usePost<API.Problem.SolutionVo, API.Problem.SolutionAddRequest>('/problem/solution/publish', params)
}


