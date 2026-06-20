import request from './request'

export function outboundList(params) { return request.get('/outbound/order/list', { params }) }
export function outboundSave(data) { return request.post('/outbound/order', data) }
export function outboundConfirm(id, params) { return request.put(`/outbound/order/confirm/${id}`, null, { params }) }
export function outboundReject(id, params) { return request.put(`/outbound/order/reject/${id}`, null, { params }) }
export function outboundDelete(id) { return request.delete(`/outbound/order/${id}`) }
