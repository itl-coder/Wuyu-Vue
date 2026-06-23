import request from '@/utils/request'

export interface DictInfo {
  id: number
  parentId: number
  dictName: string
  dictType: string
  dictValue: string
  dictSort: number
  cssClass: string
  status: number
}

export function getDictTypes(): Promise<DictInfo[]> {
  return request.get('/system/dicts/types')
}

export function getDictByType(type: string): Promise<DictInfo[]> {
  return request.get(`/system/dicts/data/${type}`)
}

export function getDictChildren(parentId: number): Promise<DictInfo[]> {
  return request.get(`/system/dicts/${parentId}/children`)
}

export function addDict(data: Partial<DictInfo>): Promise<void> {
  return request.post('/system/dicts', data)
}

export function updateDict(id: number, data: Partial<DictInfo>): Promise<void> {
  return request.put(`/system/dicts/${id}`, data)
}

export function deleteDicts(ids: number[]): Promise<void> {
  return request.delete(`/system/dicts/${ids.join(',')}`)
}
