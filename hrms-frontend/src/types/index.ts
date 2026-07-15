export type Role = 'ADMIN' | 'HR' | 'MANAGER' | 'EMPLOYEE'

export type NotificationType =
  | 'LEAVE_SUBMITTED'
  | 'LEAVE_APPROVED'
  | 'LEAVE_REJECTED'
  | 'PAYSLIP_READY'
  | 'INTERVIEW_SCHEDULED'
  | 'APPRAISAL_ACTION_NEEDED'
  | 'APPRAISAL_CYCLE_STARTED'
  | 'FEEDBACK_RECEIVED'
  | 'GENERAL'

export interface AppNotification {
  id: number
  type: NotificationType
  title: string
  message: string
  link: string | null
  read: boolean
  createdAt: string
}

export interface ApiResponse<T> {
  success: boolean
  message: string
  data: T
  timestamp: string
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  last: boolean
}

export interface UserSummary {
  id: number
  username: string
  email: string
  role: Role
  employeeId: number | null
  fullName: string
  mfaEnabled: boolean
}

export interface Employee {
  id: number
  employeeCode: string
  firstName: string
  lastName: string
  fullName: string
  gender: string | null
  dateOfBirth: string | null
  phone: string | null
  joiningDate: string
  departmentId: number | null
  departmentName: string | null
  designation: string | null
  managerId: number | null
  managerName: string | null
  bankAccountNo: string | null
  bankIfsc: string | null
  panOrSsn: string | null
  employmentStatus: 'ACTIVE' | 'ON_LEAVE' | 'TERMINATED'
  username: string
  email: string
  role: Role
}

export interface EmployeeSummary {
  id: number
  fullName: string
  designation: string | null
  departmentName: string | null
  managerId: number | null
}

export interface Department {
  id: number
  name: string
  code: string
  managerId: number | null
  managerName: string | null
}

export type AttendanceStatus = 'PRESENT' | 'ABSENT' | 'LATE' | 'HALF_DAY'

export interface HeadcountByDepartment {
  departmentName: string
  count: number
}

export interface AttendanceTrendPoint {
  date: string
  present: number
  late: number
  halfDay: number
  absent: number
}

export interface LeaveUsagePoint {
  leaveTypeName: string
  used: number
  allocated: number
}

export interface PayrollCostPoint {
  payPeriod: string
  totalNetPay: number
  employeeCount: number
}

export interface Attendance {
  id: number
  employeeId: number
  employeeName: string
  workDate: string
  clockIn: string | null
  clockOut: string | null
  status: AttendanceStatus
  netMinutes: number | null
  overtimeMinutes: number | null
}

export type AccrualType = 'NONE' | 'MONTHLY' | 'ANNUAL'

export interface LeaveType {
  id: number
  name: string
  code: string
  accrualType: AccrualType
  accrualRate: number
  annualCap: number
  carryForwardCap: number
  encashmentAllowed: boolean
  requiresDocument: boolean
  active: boolean
}

export interface LeaveBalance {
  id: number
  leaveTypeId: number
  leaveTypeName: string
  leaveTypeCode: string
  year: number
  allocated: number
  used: number
  carriedForward: number
  available: number
}

export type LeaveRequestStatus = 'PENDING' | 'APPROVED' | 'REJECTED' | 'CANCELLED'

export interface SalaryStructure {
  id: number
  employeeId: number
  employeeName: string
  basicSalary: number
  hra: number
  specialAllowance: number
  conveyance: number
  providentFund: number
  professionalTax: number
  healthInsurance: number
  effectiveFrom: string
  totalAllowances: number
  totalDeductions: number
}

export type PayrollStatus = 'DRAFT' | 'PAID' | 'REJECTED'

export interface PayrollRecord {
  id: number
  employeeId: number
  employeeName: string
  payPeriod: string
  basicSalary: number
  allowances: number
  deductions: number
  tdsAmount: number
  unpaidLeaveDays: number
  unpaidLeaveDeduction: number
  netPay: number
  status: PayrollStatus
  processedDate: string | null
  payslipAvailable: boolean
}

export type JobPostingStatus = 'DRAFT' | 'OPEN' | 'CLOSED'

export interface JobPosting {
  id: number
  title: string
  description: string
  requirements: string | null
  departmentId: number | null
  departmentName: string | null
  screeningQuestions: string | null
  status: JobPostingStatus
}

export type CandidateStage =
  | 'APPLIED'
  | 'PHONE_SCREEN'
  | 'TECHNICAL_INTERVIEW'
  | 'MANAGER_FIT'
  | 'OFFER'
  | 'HIRED'
  | 'REJECTED'

export interface Candidate {
  id: number
  jobPostingId: number
  jobPostingTitle: string
  fullName: string
  email: string
  phone: string | null
  resumePath: string | null
  source: string | null
  notes: string | null
  stage: CandidateStage
}

export type InterviewMode = 'ONSITE' | 'VIDEO' | 'PHONE'
export type InterviewStatus = 'SCHEDULED' | 'COMPLETED' | 'CANCELLED'

export interface Interview {
  id: number
  candidateId: number
  candidateName: string
  interviewerId: number
  interviewerName: string
  scheduledAt: string
  mode: InterviewMode
  notes: string | null
  status: InterviewStatus
}

export type CycleStatus = 'DRAFT' | 'ACTIVE' | 'CLOSED'

export interface AppraisalCycle {
  id: number
  name: string
  startDate: string
  endDate: string
  status: CycleStatus
}

export type GoalStatus = 'NOT_STARTED' | 'IN_PROGRESS' | 'COMPLETED' | 'AT_RISK'

export interface KeyResult {
  id: number
  description: string
  metric: string | null
  targetValue: number
  currentValue: number
}

export interface Goal {
  id: number
  employeeId: number
  employeeName: string
  cycleId: number | null
  title: string
  description: string | null
  weightage: number
  targetDate: string | null
  status: GoalStatus
  keyResults: KeyResult[]
}

export type AppraisalStatus = 'SELF_ASSESSMENT' | 'MANAGER_REVIEW' | 'HR_CALIBRATION' | 'COMPLETED'

export interface Appraisal {
  id: number
  cycleId: number
  cycleName: string
  employeeId: number
  employeeName: string
  selfAssessment: string | null
  selfAssessmentSubmittedAt: string | null
  managerReview: string | null
  managerScore: number | null
  managerReviewedAt: string | null
  hrCalibrationComments: string | null
  hrScore: number | null
  hrCalibratedAt: string | null
  status: AppraisalStatus
}

export type FeedbackType = 'PEER' | 'MANAGER_1ON1'

export interface FeedbackNote {
  id: number
  fromEmployeeId: number
  fromEmployeeName: string
  toEmployeeId: number
  toEmployeeName: string
  type: FeedbackType
  message: string
  createdAt: string
}

export interface LeaveRequest {
  id: number
  employeeId: number
  employeeName: string
  leaveTypeId: number
  leaveTypeName: string
  startDate: string
  endDate: string
  totalDays: number
  reason: string
  documentPath: string | null
  status: LeaveRequestStatus
  approvedById: number | null
  approvedByName: string | null
  comments: string | null
  createdAt: string
}
