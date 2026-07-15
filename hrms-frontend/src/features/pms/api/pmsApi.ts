import { api } from '../../../utils/axiosInstance'
import type { ApiResponse, Appraisal, AppraisalCycle, FeedbackNote, Goal } from '../../../types'

export interface CyclePayload {
  name: string
  startDate: string
  endDate: string
}

export interface KeyResultPayload {
  description: string
  metric?: string
  targetValue: number
  currentValue?: number
}

export interface GoalPayload {
  title: string
  description?: string
  weightage?: number
  targetDate?: string
  cycleId?: number
  keyResults?: KeyResultPayload[]
}

export interface FeedbackPayload {
  toEmployeeId: number
  type: string
  message: string
}

export const pmsApi = {
  cycles: () => api.get<ApiResponse<AppraisalCycle[]>>('/pms/cycles').then((res) => res.data.data),
  createCycle: (payload: CyclePayload) =>
    api.post<ApiResponse<AppraisalCycle>>('/pms/cycles', payload).then((res) => res.data.data),
  activateCycle: (id: number) => api.post<ApiResponse<AppraisalCycle>>(`/pms/cycles/${id}/activate`).then((res) => res.data.data),
  closeCycle: (id: number) => api.post<ApiResponse<AppraisalCycle>>(`/pms/cycles/${id}/close`).then((res) => res.data.data),

  myGoals: () => api.get<ApiResponse<Goal[]>>('/pms/goals/me').then((res) => res.data.data),
  teamGoals: () => api.get<ApiResponse<Goal[]>>('/pms/goals/team').then((res) => res.data.data),
  createGoal: (payload: GoalPayload) => api.post<ApiResponse<Goal>>('/pms/goals', payload).then((res) => res.data.data),
  updateGoalStatus: (id: number, status: string) =>
    api.patch<ApiResponse<Goal>>(`/pms/goals/${id}/status`, { status }).then((res) => res.data.data),
  updateKeyResultProgress: (goalId: number, keyResultId: number, currentValue: number) =>
    api.patch<ApiResponse<Goal>>(`/pms/goals/${goalId}/key-results/${keyResultId}`, { currentValue }).then((res) => res.data.data),

  myAppraisals: () => api.get<ApiResponse<Appraisal[]>>('/pms/appraisals/me').then((res) => res.data.data),
  teamAppraisals: () => api.get<ApiResponse<Appraisal[]>>('/pms/appraisals/team').then((res) => res.data.data),
  cycleAppraisals: (cycleId: number) =>
    api.get<ApiResponse<Appraisal[]>>(`/pms/appraisals/cycle/${cycleId}`).then((res) => res.data.data),
  submitSelfAssessment: (id: number, selfAssessment: string) =>
    api.post<ApiResponse<Appraisal>>(`/pms/appraisals/${id}/self-assessment`, { selfAssessment }).then((res) => res.data.data),
  submitManagerReview: (id: number, managerReview: string, managerScore: number) =>
    api
      .post<ApiResponse<Appraisal>>(`/pms/appraisals/${id}/manager-review`, { managerReview, managerScore })
      .then((res) => res.data.data),
  submitHrCalibration: (id: number, hrCalibrationComments: string, hrScore: number) =>
    api
      .post<ApiResponse<Appraisal>>(`/pms/appraisals/${id}/hr-calibration`, { hrCalibrationComments, hrScore })
      .then((res) => res.data.data),

  giveFeedback: (payload: FeedbackPayload) =>
    api.post<ApiResponse<FeedbackNote>>('/pms/feedback', payload).then((res) => res.data.data),
  receivedFeedback: () => api.get<ApiResponse<FeedbackNote[]>>('/pms/feedback/received').then((res) => res.data.data),
  givenFeedback: () => api.get<ApiResponse<FeedbackNote[]>>('/pms/feedback/given').then((res) => res.data.data),
}
