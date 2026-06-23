import request from '@/utils/request'

/** 登录日志 */
export interface LoginLog {
  id: number
  username: string
  ipAddress: string
  userAgent: string
  status: number
  message: string
  loginTime: string
}

/** 操作日志 */
export interface OperationLog {
  id: number
  operator: string
  module: string
  businessType: string
  requestMethod: string
  requestUrl: string
  requestParams: string
  ipAddress: string
  status: number
  errorMsg: string
  elapsed: number
  operationTime: string
}

/** 接口访问日志 */
export interface ApiLog {
  id: number
  requestMethod: string
  requestUrl: string
  requestParams: string
  ipAddress: string
  responseCode: number
  elapsed: number
  operator: string
  userAgent: string
  accessTime: string
}

/** 分页查询参数 */
export interface LogQuery {
  pageNum: number
  pageSize: number
  keyword?: string
  status?: number
  module?: string
  requestMethod?: string
  responseCode?: number
}

/** 分页结果 */
export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
}

// ==================== 登录日志 ====================

/** 查询登录日志 */
export function getLoginLogs(params: LogQuery): Promise<PageResult<LoginLog>> {
  return request.get('/system/login-logs', { params })
}

/** 清空登录日志 */
export function cleanLoginLogs(): Promise<void> {
  return request.delete('/system/login-logs/clean')
}

// ==================== 操作日志 ====================

/** 查询操作日志 */
export function getOperationLogs(params: LogQuery): Promise<PageResult<OperationLog>> {
  return request.get('/system/operation-logs', { params })
}

/** 清空操作日志 */
export function cleanOperationLogs(): Promise<void> {
  return request.delete('/system/operation-logs/clean')
}

// ==================== 接口访问日志 ====================

/** 查询接口访问日志 */
export function getApiLogs(params: LogQuery): Promise<PageResult<ApiLog>> {
  return request.get('/system/api-logs', { params })
}

/** 清空接口访问日志 */
export function cleanApiLogs(): Promise<void> {
  return request.delete('/system/api-logs/clean')
}
