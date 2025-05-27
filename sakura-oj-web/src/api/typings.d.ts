declare namespace API {
  // ============= 通用类型 =============
  interface AuthParams {
     authType: string
     data: string
  }

  interface OssImageRes {
    code: number
    data: string
    message: string
  }

  interface DeleteRequest {
    id?: number
  }

  interface getUserByIdParams {
    id: number
  }

  interface OrderItem {
    column?: string
    asc?: boolean
  }

  // ============= 用户模块相关类型 =============
  interface PageUser {
    records?: User[]
    total?: number
    size?: number
    current?: number
    orders?: OrderItem[]
    optimizeCountSql?: PageUser
    searchCount?: PageUser
    optimizeJoinOfCountSql?: boolean
    maxLimit?: number
    countId?: string
    pages?: number
  }

  interface User {
    id?: number
    userAccount?: string
    userPassword?: string
    unionId?: string
    mpOpenId?: string
    userName?: string
    userAvatar?: string
    userProfile?: string
    userRole?: string
    createTime?: string
    updateTime?: string
    isDelete?: number
  }

  interface LoginUser {
    id?: number
    userAccount?: string
    userName?: string
    userAvatar?: string
    userProfile?: string
    userRole?: string
    createTime?: string
    updateTime?: string
  }

  interface UserAddRequest {
    userName?: string
    userAccount?: string
    userAvatar?: string
    userRole?: string
  }


  interface UserQueryRequest {
    current?: number
    pageSize?: number
    id?: number
    userName?: string
    userProfile?: string
    userRole?: string
    userAccount?: string
  }

  interface UserUpdateRequest {
    id?: number
    userName?: string
    userAvatar?: string
    userProfile?: string
    userRole?: string
  }

  interface UserUpdateMyRequest {
    userName?: string
    userAvatar?: string
    userProfile?: string
  }

  interface UserLoginRequest {
    userAccount: string
    userPassword: string
    checkPassword: string
  }

  interface Tag {
    id: number;
    name: string;
    category: number;
  }

  // ============= 题目模块相关类型 =============
  namespace Problem {
    // 题目基本信息
    interface ProblemVO {
      id: number
      title: string
      tags: string[]
      tagsList: Tag[]
      content: string
      submitNum: number
      acceptedNum: number
      difficulty: string
      judgeConfig: JudgeConfig
      judgeCaseList: JudgeCase[]
      createTime: string
      updateTime: string
    }

    // 判题配置
    interface JudgeConfig {
      time_limit: number;
      memory_limit: number;
    }

    // 判题用例
    interface JudgeCase {
      id?: number;
      problemId?: number;
      input: string;
      output: string;
    }

    // 题目添加请求
    interface ProblemAddRequest {
      title: string;
      content: string;
      judgeCaseList?: JudgeCase[];
      difficulty?: string;
      judgeConfig: JudgeConfig;
      tags?: number[];
    }

    // 题目更新请求
    interface ProblemUpdateRequest {
      id: number;
      content: string;
      difficulty?: string;
      judgeConfig: JudgeConfig;
      tags?: number[];
      judgeCaseList?: JudgeCase[];
      status?: number;
    }

    // 题目查询请求
    interface ProblemQueryRequest {
      current?: number;
      pageSize?: number;
      sortField?: string;
      sortOrder?: string;
      id?: number;
      title?: string;
      content?: string;
      searchText?: string;
      submitNum?: number;
      acceptedNum?: number;
      difficulty?: string;
      tags?: number[];
    }

    // 题目
    interface Problem {
      id: number;
      title: string;
      content: string;
      submitNum: number;
      acceptedNum: number;
      difficulty: string;
      judgeConfig: string;
      userId: number;
      createTime: string;
      updateTime: string;
      status: number;
      isDelete: number;
    }

    // 题目分页结果
    interface ProblemPage {
      records: Problem[];
      total: number;
      size: number;
      current: number;
      orders: OrderItem[];
      optimizeCountSql: boolean;
      searchCount: boolean;
      optimizeJoinOfCountSql: boolean;
      maxLimit: number;
      countId: string;
    }

    // 题目视图分页结果
    interface ProblemVOPage {
      records: ProblemVO[];
      total: number;
      size: number;
      current: number;
      orders: OrderItem[];
      optimizeCountSql: boolean;
      searchCount: boolean;
      optimizeJoinOfCountSql: boolean;
      maxLimit: number;
      countId: string;
    }

    // 题目提交记录
    interface ProblemSubmit {
      id: number
      problemId: number
      userId: number
      status: number
      language: string
      code: string
      judgeInfo: string
      createTime: string;
      updateTime: string;
    }

    interface JudgeInfo {
      time: number
      memory: number
      message: string
      failedCases?: Array<{
        caseIndex: number
        input: string
        expectedOutput: string
        actualOutput: string
        reason: string
      }>
      errorType?: string;
    }

    interface SubmitVo {
      id: number
      problemId: number
      language: string
      code: string
      judgeInfo: JudgeInfo
      status: number
    }

    interface SubmitVoPage {
      records: SubmitVo[];
      total: number;
      size: number;
      current: number;
      orders: OrderItem[];
      optimizeCountSql: boolean;
      searchCount: boolean;
      optimizeJoinOfCountSql: boolean;
      maxLimit: number;
      countId: string;
    }

    // 题目提交请求
    interface ProblemSubmitRequest {
      problemId: number
      code: string
      language: string
    }

    // 题目提交查请求
    interface SubmitQueryRequest {
      id?: number
      problemId: number
      status?: number
      language?: string
    }

    interface SolutionVo {
      id: string
      problemId: string
      userId: string
      username: string
      avatar: string
      title: string
      content: string
      createTime: string
    }

    interface RecentlySolutionVo {
      id: string
      title: string
      views: number
    }

    interface SolutionVoPage {
      records: SolutionVo[];
      total: number;
      size: number;
      current: number;
      orders: OrderItem[];
      optimizeCountSql: boolean;
      searchCount: boolean;
      optimizeJoinOfCountSql: boolean;
      maxLimit: number;
      countId: string;
    }

    interface SolutionQueryRequest {
      id?: number
      problemId: number
      title?: string
      language?: string
      tags?: number[]
    }

    interface SolutionAddRequest {
      problemId: number
      title: string
      content: string
      tags?: number[]
    }

    interface UserLanguageSubmitVo {
      language: string
      submitCount: number
    }

    interface RecentPassVo {
      submissionId: number
      problemId: number
      title: string
      passTime: string
    }
  }

   /** 每日提交统计 */
   interface DailySubmissionStat {
    submitDate?: string; // 后端返回的是 submitDate
    count?: number;
  }
  
  /** 获取提交统计参数 */
  interface SubmissionStatsParams {
      period?: string; // "pastYear" 或 "YYYY"
      startDate?: string; // YYYY-MM-DD
      endDate?: string; // YYYY-MM-DD
      // 注意：根据你的接口设计，通常 period 和 startDate/endDate 是互斥的，
      // 或者 period 优先。API 函数内部需要处理好这一点。
      // 这里为了方便调用，暂时都列出。
  }

  /** 获取积分排行榜参数 */
  interface ScoreRankParams {
    pageSize?: number;
  }
  interface UserRankVo {
    userId: number;
    username: string;
    submitCount: number;
    score: number;
    rank: number;
  }

  /** 获取热门题目参数 */
  interface HotProblemParams {
    limit?: number;
    periodDays?: number;
  }

  interface HotProblemVo {
    id: number;
    title: string;
    submitNum: number;
    acceptedNum: number;
    tags: string; // 逗号分隔的标签
    difficulty: string;
  }

  // 为了向后兼容，保留原有的类型引用方式
  // 这些类型只是对 Problem 命名空间中对应类型的引用
  interface JudgeConfig extends Problem.JudgeConfig {}
  interface JudgeCase extends Problem.JudgeCase {}
  interface ProblemAddRequest extends Problem.ProblemAddRequest {}
  interface ProblemUpdateRequest extends Problem.ProblemUpdateRequest {}
  interface ProblemQueryRequest extends Problem.ProblemQueryRequest {}
  interface Problem extends Problem.Problem {}
  interface ProblemVO extends Problem.ProblemVO {}
  interface ProblemPage extends Problem.ProblemPage {}
  interface ProblemVOPage extends Problem.ProblemVOPage {}
  interface ProblemSubmitRequest extends Problem.ProblemSubmitRequest {} 
}
