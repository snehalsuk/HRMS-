import { api } from '../../../utils/axiosInstance'
import type { ApiResponse, Candidate, Interview, JobPosting } from '../../../types'

export interface JobPostingPayload {
  title: string
  description: string
  requirements?: string
  departmentId?: number
  screeningQuestions?: string
  status: string
}

export interface CandidatePayload {
  fullName: string
  email: string
  phone?: string
  source?: string
  notes?: string
  resume?: File
}

export interface InterviewPayload {
  candidateId: number
  interviewerId: number
  scheduledAt: string
  mode: string
  notes?: string
}

export const atsApi = {
  jobPostings: () => api.get<ApiResponse<JobPosting[]>>('/ats/job-postings').then((res) => res.data.data),

  createJobPosting: (payload: JobPostingPayload) =>
    api.post<ApiResponse<JobPosting>>('/ats/job-postings', payload).then((res) => res.data.data),

  updateJobPosting: (id: number, payload: JobPostingPayload) =>
    api.put<ApiResponse<JobPosting>>(`/ats/job-postings/${id}`, payload).then((res) => res.data.data),

  candidates: (jobPostingId: number) =>
    api.get<ApiResponse<Candidate[]>>(`/ats/job-postings/${jobPostingId}/candidates`).then((res) => res.data.data),

  addCandidate: (jobPostingId: number, payload: CandidatePayload) => {
    const form = new FormData()
    form.append('fullName', payload.fullName)
    form.append('email', payload.email)
    if (payload.phone) form.append('phone', payload.phone)
    if (payload.source) form.append('source', payload.source)
    if (payload.notes) form.append('notes', payload.notes)
    if (payload.resume) form.append('resume', payload.resume)
    return api
      .post<ApiResponse<Candidate>>(`/ats/job-postings/${jobPostingId}/candidates`, form, {
        headers: { 'Content-Type': 'multipart/form-data' },
      })
      .then((res) => res.data.data)
  },

  updateCandidateStage: (id: number, stage: string) =>
    api.patch<ApiResponse<Candidate>>(`/ats/candidates/${id}/stage`, { stage }).then((res) => res.data.data),

  downloadResume: async (id: number, fileName: string) => {
    const response = await api.get(`/ats/candidates/${id}/resume`, { responseType: 'blob' })
    const url = window.URL.createObjectURL(new Blob([response.data]))
    const link = document.createElement('a')
    link.href = url
    link.download = fileName
    document.body.appendChild(link)
    link.click()
    link.remove()
    window.URL.revokeObjectURL(url)
  },

  interviewsForCandidate: (candidateId: number) =>
    api.get<ApiResponse<Interview[]>>(`/ats/interviews/candidate/${candidateId}`).then((res) => res.data.data),

  scheduleInterview: (payload: InterviewPayload) =>
    api.post<ApiResponse<Interview>>('/ats/interviews', payload).then((res) => res.data.data),

  updateInterviewStatus: (id: number, status: string) =>
    api.patch<ApiResponse<Interview>>(`/ats/interviews/${id}/status`, { status }).then((res) => res.data.data),
}
