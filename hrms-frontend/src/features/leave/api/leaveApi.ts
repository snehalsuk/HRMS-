import { api } from '../../../utils/axiosInstance'
import type { ApiResponse, LeaveBalance, LeaveRequest, LeaveType, PageResponse } from '../../../types'

export interface LeaveApplyPayload {
  leaveTypeId: number
  startDate: string
  endDate: string
  reason: string
  document?: File
}

export interface LeaveTypePayload {
  name: string
  code: string
  accrualType: string
  accrualRate: number
  annualCap: number
  carryForwardCap: number
  encashmentAllowed: boolean
  requiresDocument: boolean
  active: boolean
}

export const leaveApi = {
  activeTypes: () => api.get<ApiResponse<LeaveType[]>>('/leave-types').then((res) => res.data.data),

  allTypes: () => api.get<ApiResponse<LeaveType[]>>('/leave-types/all').then((res) => res.data.data),

  createType: (payload: LeaveTypePayload) =>
    api.post<ApiResponse<LeaveType>>('/leave-types', payload).then((res) => res.data.data),

  updateType: (id: number, payload: LeaveTypePayload) =>
    api.put<ApiResponse<LeaveType>>(`/leave-types/${id}`, payload).then((res) => res.data.data),

  myBalances: (year?: number) =>
    api.get<ApiResponse<LeaveBalance[]>>('/leave/balances', { params: { year } }).then((res) => res.data.data),

  apply: (payload: LeaveApplyPayload) => {
    const form = new FormData()
    form.append('leaveTypeId', String(payload.leaveTypeId))
    form.append('startDate', payload.startDate)
    form.append('endDate', payload.endDate)
    form.append('reason', payload.reason)
    if (payload.document) {
      form.append('document', payload.document)
    }
    return api
      .post<ApiResponse<LeaveRequest>>('/leave/requests', form, { headers: { 'Content-Type': 'multipart/form-data' } })
      .then((res) => res.data.data)
  },

  myRequests: (page = 0, size = 20) =>
    api
      .get<ApiResponse<PageResponse<LeaveRequest>>>('/leave/requests/me', { params: { page, size } })
      .then((res) => res.data.data),

  pendingForTeam: () =>
    api.get<ApiResponse<LeaveRequest[]>>('/leave/requests/pending/team').then((res) => res.data.data),

  approve: (id: number, comments?: string) =>
    api.post<ApiResponse<LeaveRequest>>(`/leave/requests/${id}/approve`, { comments }).then((res) => res.data.data),

  reject: (id: number, comments?: string) =>
    api.post<ApiResponse<LeaveRequest>>(`/leave/requests/${id}/reject`, { comments }).then((res) => res.data.data),

  cancel: (id: number) => api.post<ApiResponse<LeaveRequest>>(`/leave/requests/${id}/cancel`).then((res) => res.data.data),

  teamCalendar: (start: string, end: string) =>
    api.get<ApiResponse<LeaveRequest[]>>('/leave/team-calendar', { params: { start, end } }).then((res) => res.data.data),

  runAccrual: () => api.post<ApiResponse<number>>('/leave/accrual/run').then((res) => res.data.data),
}
