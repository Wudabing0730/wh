import request from './request'

export function stockList(params) { return request.get('/stock/current/list', { params }) }
export function borrowList(params) { return request.get('/stock/borrow/list', { params }) }
export function borrowSave(data) { return request.post('/stock/borrow', data) }
export function borrowReturn(id, data) { return request.put(`/stock/borrow/return/${id}`, data) }
export function borrowDelete(id) { return request.delete(`/stock/borrow/${id}`) }
export function checkList(params) { return request.get('/stock/check/list', { params }) }
export function checkSave(data) { return request.post('/stock/check', data) }
export function checkProcess(id) { return request.put(`/stock/check/process/${id}`) }
export function checkCancel(id) { return request.put(`/stock/check/cancel/${id}`) }
export function checkDelete(id) { return request.delete(`/stock/check/${id}`) }
