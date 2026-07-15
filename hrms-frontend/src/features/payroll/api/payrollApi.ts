import { api } from '../../../utils/axiosInstance'
import type { ApiResponse, PageResponse, PayrollRecord, SalaryStructure } from '../../../types'

export interface SalaryStructurePayload {
  basicSalary: number
  hra: number
  specialAllowance: number
  conveyance: number
  providentFund: number
  professionalTax: number
  healthInsurance: number
  effectiveFrom: string
}

export const payrollApi = {
  getSalaryStructure: (employeeId: number) =>
    api.get<ApiResponse<SalaryStructure>>(`/payroll/salary-structures/${employeeId}`).then((res) => res.data.data),

  saveSalaryStructure: (employeeId: number, payload: SalaryStructurePayload) =>
    api
      .put<ApiResponse<SalaryStructure>>(`/payroll/salary-structures/${employeeId}`, payload)
      .then((res) => res.data.data),

  run: (payPeriod: string) =>
    api.post<ApiResponse<PayrollRecord[]>>('/payroll/run', null, { params: { payPeriod } }).then((res) => res.data.data),

  byPeriod: (payPeriod: string) =>
    api.get<ApiResponse<PayrollRecord[]>>(`/payroll/period/${payPeriod}`).then((res) => res.data.data),

  markPaid: (id: number) => api.post<ApiResponse<PayrollRecord>>(`/payroll/${id}/mark-paid`).then((res) => res.data.data),

  reject: (id: number) => api.post<ApiResponse<PayrollRecord>>(`/payroll/${id}/reject`).then((res) => res.data.data),

  mine: (page = 0, size = 12) =>
    api.get<ApiResponse<PageResponse<PayrollRecord>>>('/payroll/me', { params: { page, size } }).then((res) => res.data.data),

  downloadPayslip: async (id: number, fileName: string) => {
    const response = await api.get(`/payroll/${id}/payslip`, { responseType: 'blob' })
    const url = window.URL.createObjectURL(new Blob([response.data]))
    const link = document.createElement('a')
    link.href = url
    link.download = fileName
    document.body.appendChild(link)
    link.click()
    link.remove()
    window.URL.revokeObjectURL(url)
  },
}
