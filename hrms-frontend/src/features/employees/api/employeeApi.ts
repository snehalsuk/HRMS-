import { api } from '../../../utils/axiosInstance'
import type { ApiResponse, Department, Employee, EmployeeSummary, PageResponse } from '../../../types'

export interface EmployeeSearchParams {
  search?: string
  departmentId?: number
  status?: string
  designation?: string
  joinedAfter?: string
  joinedBefore?: string
  page?: number
  size?: number
}

export interface EmployeeCreatePayload {
  username: string
  email: string
  password: string
  role: string
  firstName: string
  lastName: string
  gender?: string
  dateOfBirth?: string
  phone?: string
  joiningDate: string
  departmentId?: number
  designation?: string
  managerId?: number
  bankAccountNo?: string
  bankIfsc?: string
  panOrSsn?: string
}

export interface EmployeeUpdatePayload {
  firstName: string
  lastName: string
  gender?: string
  dateOfBirth?: string
  phone?: string
  departmentId?: number
  designation?: string
  managerId?: number
  bankAccountNo?: string
  bankIfsc?: string
  panOrSsn?: string
  employmentStatus?: string
}

export const employeeApi = {
  search: (params: EmployeeSearchParams) =>
    api.get<ApiResponse<PageResponse<Employee>>>('/employees', { params }).then((res) => res.data.data),

  getById: (id: number) => api.get<ApiResponse<Employee>>(`/employees/${id}`).then((res) => res.data.data),

  getMe: () => api.get<ApiResponse<Employee>>('/employees/me').then((res) => res.data.data),

  orgChart: () => api.get<ApiResponse<EmployeeSummary[]>>('/employees/org-chart').then((res) => res.data.data),

  create: (payload: EmployeeCreatePayload) =>
    api.post<ApiResponse<Employee>>('/employees', payload).then((res) => res.data.data),

  update: (id: number, payload: EmployeeUpdatePayload) =>
    api.put<ApiResponse<Employee>>(`/employees/${id}`, payload).then((res) => res.data.data),

  remove: (id: number) => api.delete<ApiResponse<null>>(`/employees/${id}`).then((res) => res.data.data),
}

export const departmentApi = {
  findAll: () => api.get<ApiResponse<Department[]>>('/departments').then((res) => res.data.data),
}
