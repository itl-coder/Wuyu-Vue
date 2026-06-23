/** 用户实体 */
export interface UserInfo {
  id: number
  username: string
  nickname: string
  email: string
  phone: string
  avatar: string
  status: number
  gender: number
  remark: string
  createTime: string
}

/** 登录请求 */
export interface LoginRequest {
  username: string
  password: string
  captcha?: string
  captchaKey?: string
}

/** 登录响应 */
export interface LoginResponse {
  token: string
  expiresIn: number
}

/** 当前用户信息（含角色和权限） */
export interface UserInfoResponse {
  user: UserInfo
  roles: string[]
  permissions: string[]
}
