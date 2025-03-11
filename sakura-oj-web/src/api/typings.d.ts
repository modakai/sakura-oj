declare namespace API {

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
}
