import request from './request'

export function dashboardOverview() { return request.get('/dashboard/overview') }
export function dashboardCharts() { return request.get('/dashboard/charts') }
