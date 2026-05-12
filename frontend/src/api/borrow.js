import request from '@/utils/request'

export const applyBorrow = (data) => {
  return request({
    url: '/borrow/apply',
    method: 'post',
    data
  })
}

export const approveBorrow = (id) => {
  return request({
    url: `/borrow/${id}/approve`,
    method: 'post'
  })
}

export const rejectBorrow = (id, reason) => {
  return request({
    url: `/borrow/${id}/reject`,
    method: 'post',
    data: { reason }
  })
}

export const returnDevice = (id) => {
  return request({
    url: `/borrow/${id}/return`,
    method: 'post'
  })
}

export const getBorrowList = (params) => {
  return request({
    url: '/borrow',
    method: 'get',
    params
  })
}

export const getPendingRecords = () => {
  return request({
    url: '/borrow/pending',
    method: 'get'
  })
}

export const getMyRecords = (params) => {
  return request({
    url: '/borrow/my-records',
    method: 'get',
    params
  })
}

export const getBorrowStatistics = () => {
  return request({
    url: '/borrow/statistics',
    method: 'get'
  })
}
