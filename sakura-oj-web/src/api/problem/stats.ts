import { useGet } from '@/utils/request'; // 确认路径是否正确

/**
 * 获取用户提交统计信息 (热力图数据)
 * @param params - 查询参数 (period 或 startDate/endDate)
 */
export const getSubmissionStatsApi = (params: API.SubmissionStatsParams) => {
  // 后端接口返回的是 BaseResponse<DailySubmissionStat[]>
  return useGet<API.DailySubmissionStat[]>('/statistic/submission-stats', params);
};