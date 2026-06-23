/** 统一返回体 */
export interface R<T = any> {
  code: number
  msg: string
  data: T
}

/** 分页结果 */
export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}
