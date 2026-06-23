import request from '@/utils/request'

interface ConfigItem {
  id: number
  configName: string
  configKey: string
  configValue: string
  defaultValue: string | null
  configType: number
  remark: string
  createTime: string
}

interface ConfigPage {
  records: ConfigItem[]
  total: number
}

/** 分页查询配置列表 */
export function getConfigList(params: { pageNum: number; pageSize: number; keyword?: string }): Promise<ConfigPage> {
  return request.get('/system/configs', { params })
}

/** 根据 key 查询配置值（公开接口） */
export function getConfigByKey(key: string): Promise<string> {
  return request.get(`/system/configs/key/${key}`)
}

/** 新增配置 */
export function addConfig(data: Partial<ConfigItem>): Promise<void> {
  return request.post('/system/configs', data)
}

/** 更新配置 */
export function updateConfig(id: number, data: Partial<ConfigItem>): Promise<void> {
  return request.put(`/system/configs/${id}`, data)
}

/** 删除配置 */
export function deleteConfigs(ids: number[]): Promise<void> {
  return request.delete(`/system/configs/${ids.join(',')}`)
}

/** 重置单个配置为默认值 */
export function resetConfig(id: number): Promise<void> {
  return request.put(`/system/configs/reset/${id}`)
}

/** 重置所有配置为默认值 */
export function resetAllConfigs(): Promise<{ count: number }> {
  return request.put('/system/configs/reset-all')
}
