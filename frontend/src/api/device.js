import request from '@/utils/request'

export const getDeviceList = (params) => {
  return request({
    url: '/devices',
    method: 'get',
    params
  })
}

export const getAllDevices = () => {
  return request({
    url: '/devices/all',
    method: 'get'
  })
}

export const getDeviceById = (id) => {
  return request({
    url: `/devices/${id}`,
    method: 'get'
  })
}

export const addDevice = (data) => {
  return request({
    url: '/devices',
    method: 'post',
    data
  })
}

export const updateDevice = (id, data) => {
  return request({
    url: `/devices/${id}`,
    method: 'put',
    data
  })
}

export const deleteDevice = (id) => {
  return request({
    url: `/devices/${id}`,
    method: 'delete'
  })
}

export const getDeviceStatistics = () => {
  return request({
    url: '/devices/statistics',
    method: 'get'
  })
}

export const updateMaintenancePlan = (id, cycle) => {
  return request({
    url: `/devices/${id}/maintenance-plan`,
    method: 'put',
    params: { cycle }
  })
}
