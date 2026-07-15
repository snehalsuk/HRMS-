import { api } from '../../../utils/axiosInstance'
import type {
  ApiResponse,
  AttendanceTrendPoint,
  HeadcountByDepartment,
  LeaveUsagePoint,
  PayrollCostPoint,
} from '../../../types'

export const analyticsApi = {
  headcountByDepartment: () =>
    api.get<ApiResponse<HeadcountByDepartment[]>>('/analytics/headcount-by-department').then((res) => res.data.data),

  attendanceTrend: (days = 14) =>
    api
      .get<ApiResponse<AttendanceTrendPoint[]>>('/analytics/attendance-trend', { params: { days } })
      .then((res) => res.data.data),

  leaveUsage: (year?: number) =>
    api.get<ApiResponse<LeaveUsagePoint[]>>('/analytics/leave-usage', { params: { year } }).then((res) => res.data.data),

  payrollCostTrend: (months = 6) =>
    api
      .get<ApiResponse<PayrollCostPoint[]>>('/analytics/payroll-cost-trend', { params: { months } })
      .then((res) => res.data.data),
}
