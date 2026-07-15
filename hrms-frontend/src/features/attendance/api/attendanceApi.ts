import { api } from '../../../utils/axiosInstance'
import type { ApiResponse, Attendance, PageResponse } from '../../../types'

export const attendanceApi = {
  clockIn: (coords?: { latitude: number; longitude: number }) =>
    api.post<ApiResponse<Attendance>>('/attendance/clock-in', coords ?? {}).then((res) => res.data.data),

  clockOut: (coords?: { latitude: number; longitude: number }) =>
    api.post<ApiResponse<Attendance>>('/attendance/clock-out', coords ?? {}).then((res) => res.data.data),

  today: () => api.get<ApiResponse<Attendance | null>>('/attendance/today').then((res) => res.data.data),

  history: (page = 0, size = 30) =>
    api
      .get<ApiResponse<PageResponse<Attendance>>>('/attendance/history', { params: { page, size } })
      .then((res) => res.data.data),

  historyForEmployee: (employeeId: number, page = 0, size = 30) =>
    api
      .get<ApiResponse<PageResponse<Attendance>>>(`/attendance/employee/${employeeId}`, { params: { page, size } })
      .then((res) => res.data.data),

  team: (start: string, end: string) =>
    api.get<ApiResponse<Attendance[]>>('/attendance/team', { params: { start, end } }).then((res) => res.data.data),
}
