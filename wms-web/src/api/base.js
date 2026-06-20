import request from './request'

export function categoryList() { return request.get('/base/category/list') }
export function categorySave(data) { return request.post('/base/category', data) }
export function categoryUpdate(data) { return request.put('/base/category', data) }
export function categoryDelete(id) { return request.delete(`/base/category/${id}`) }

export function locationList() { return request.get('/base/location/list') }
export function locationSave(data) { return request.post('/base/location', data) }
export function locationUpdate(data) { return request.put('/base/location', data) }
export function locationDelete(id) { return request.delete(`/base/location/${id}`) }

export function productList(params) { return request.get('/base/product/list', { params }) }
export function productAll() { return request.get('/base/product/all') }
export function productSave(data) { return request.post('/base/product', data) }
export function productUpdate(data) { return request.put('/base/product', data) }
export function productDelete(id) { return request.delete(`/base/product/${id}`) }
