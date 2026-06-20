import request from './request'

export function inboundList(params) { return request.get('/inbound/order/list', { params }) }
export function inboundSave(data) { return request.post('/inbound/order', data) }
export function inboundConfirm(id, params) { return request.put(`/inbound/order/confirm/${id}`, null, { params }) }
export function inboundReject(id, params) { return request.put(`/inbound/order/reject/${id}`, null, { params }) }
export function inboundDelete(id) { return request.delete(`/inbound/order/${id}`) }
